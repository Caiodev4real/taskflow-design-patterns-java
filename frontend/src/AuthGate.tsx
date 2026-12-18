import {useCallback,useEffect,useMemo,useState} from 'react';
import type {FormEvent} from 'react';
import {ArrowRight,CheckCircle2,Eye,EyeOff,LockKeyhole,Mail,UserRound} from 'lucide-react';
import App from './App.tsx';
import {createRepository} from './config.ts';
export type UserProfile={id:string;displayName:string;email:string};
type Session={accessToken:string;tokenType:string;expiresIn:number;user:UserProfile;deadline:number};

function parseSession(value:unknown):Session {
 if(!value||typeof value!=='object')throw Error('Resposta inválida de autenticação.');
 const v=value as Omit<Session,'deadline'>;
 if(typeof v.accessToken!=='string'||v.tokenType!=='Bearer'||typeof v.expiresIn!=='number'||v.expiresIn<=0||
    typeof v.user?.id!=='string'||typeof v.user?.displayName!=='string'||typeof v.user?.email!=='string')throw Error('Resposta inválida de autenticação.');
 return {...v,deadline:Date.now()+v.expiresIn*1000};
}
export default function AuthGate(){
 const [session,setSession]=useState<Session|null>(null);
 const [register,setRegister]=useState(false);
 const [name,setName]=useState('');
 const [email,setEmail]=useState('');
 const [password,setPassword]=useState('');
 const [visible,setVisible]=useState(false);
 const [busy,setBusy]=useState(false);
 const [error,setError]=useState('');
 const signOut=useCallback(()=>{setSession(null);setPassword('');setVisible(false);setError('');setRegister(false);},[]);
 const expired=useCallback(()=>{signOut();setError('Sessão encerrada. Entre novamente.');},[signOut]);
 const repo=useMemo(()=>session?createRepository(session.accessToken,expired):null,[session,expired]);
 useEffect(()=>{if(!session)return;const t=window.setTimeout(expired,Math.max(0,session.deadline-Date.now()));return()=>clearTimeout(t);},[session,expired]);
 const submit=async(e:FormEvent)=>{
  e.preventDefault();if(busy)return;
  if(register&&new TextEncoder().encode(password).length>72){setError('A senha deve ter no máximo 72 bytes.');return;}
  setBusy(true);setError('');
  try{
   const response=await fetch('/api/auth/'+(register?'register':'login'),{method:'POST',headers:{'Content-Type':'application/json','Accept':'application/json'},body:JSON.stringify({...(register?{displayName:name.trim()}:{}),email:email.trim(),password}),cache:'no-store'});
   if(!response.ok){
    if(response.status===401)throw Error('E-mail ou senha inválidos.');
    if(response.status===409)throw Error('Não foi possível cadastrar essa conta. Tente entrar ou use outro e-mail.');
    if(response.status===400)throw Error('Verifique os dados informados. Para cadastro, use pelo menos 12 caracteres na senha.');
    throw Error('Serviço temporariamente indisponível. Tente novamente em instantes.');
   }
   setSession(parseSession(await response.json()));setPassword('');setVisible(false);
  }catch(e){setError(e instanceof Error?e.message:'Não foi possível conectar.');}
  finally{setBusy(false);}
 };
 if(session&&repo)return <App key={session.user.id} repository={repo} user={session.user} onLogout={signOut}/>;
 return <main className="auth-shell">
  <section className="auth-side">
   <div className="brand auth-brand"><div className="brand-icon"><img src="/prumo.svg" width={42} height={42} alt=""/></div><div><strong>Prumo<span>.</span></strong></div></div>
   <div className="auth-hero"><div className="auth-orbit"><div className="auth-panel-mock"><div className="flex items-center gap-3"><div className="brand-icon"><CheckCircle2 size={24}/></div><div><strong>Sua semana, organizada.</strong><div className="auth-mini-muted">Um passo de cada vez.</div></div></div><div className="auth-mock-line"><span>Priorize o que importa</span><span className="auth-mock-tag">Em andamento</span></div><div className="auth-mock-line"><span>Planeje seu próximo dia</span><CheckCircle2 size={17}/></div><div className="auth-mock-line"><span>Acompanhe seu progresso</span><CheckCircle2 size={17}/></div><div className="auth-progress"><i/></div></div></div>
   <h1>Organize seu dia.<br/><span>Encontre sua direção.</span></h1><p>Um espaço pessoal para planejar tarefas, acompanhar prioridades e avançar nos seus projetos.</p></div>
   <div className="auth-side-footer"><LockKeyhole size={15}/> Seu workspace é individual.</div>
  </section>
  <section className="auth-main"><div className="auth-card">
   <div className="auth-mark"><LockKeyhole size={23}/></div>
   <h2>{register?'Crie sua conta':'Bem-vindo de volta'}</h2>
   <p>{register?'Comece a organizar suas tarefas.':'Entre para acessar suas tarefas.'}</p>
   <form onSubmit={submit} className="auth-form">
    {register&&<label>Nome<div className="auth-input"><UserRound size={17}/><input name="displayName" required maxLength={100} autoComplete="name" value={name} onChange={e=>setName(e.target.value)} placeholder="Seu nome"/></div></label>}
    <label>E-mail<div className="auth-input"><Mail size={17}/><input name="email" type="email" required maxLength={254} autoComplete="email" value={email} onChange={e=>setEmail(e.target.value)} placeholder="voce@exemplo.com"/></div></label>
    <label>Senha<div className="auth-input"><LockKeyhole size={17}/><input name="password" type={visible?'text':'password'} required minLength={register?12:1} maxLength={72} autoComplete={register?'new-password':'current-password'} value={password} onChange={e=>setPassword(e.target.value)} placeholder={register?'Mínimo de 12 caracteres':'Digite sua senha'}/><button type="button" className="icon-button" aria-label={visible?'Ocultar senha':'Mostrar senha'} onClick={()=>setVisible(!visible)}>{visible?<EyeOff size={17}/>:<Eye size={17}/>}</button></div></label>
    {error&&<div role="alert" className="error-banner">{error}</div>}
    <button type="submit" className="primary-btn auth-submit" disabled={busy}>{busy?'Aguarde...':register?'Criar conta':'Entrar'}<ArrowRight size={17}/></button>
   </form>
   <p className="auth-switch">{register?'Já possui uma conta?':'Ainda não tem conta?'} <button type="button" disabled={busy} onClick={()=>{setRegister(!register);setError('');setPassword('');setVisible(false);}}>{register?'Entrar':'Criar conta'}</button></p>
  </div></section>
 </main>;
}
