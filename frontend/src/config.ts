import type {TaskRepository} from './repository.ts';
import {HttpTaskRepository} from './httpRepository.ts';
import type {HttpTaskContract} from './httpRepository.ts';
import {categories,priorities,statuses} from './tasks.ts';
import type {Task} from './tasks.ts';

function decodeTask(json:unknown):Task {
  if(!json || typeof json!=='object')throw Error('Resposta inválida da API.');
  const t=json as Record<string,unknown>;
  const strings=['id','title','description','status','priority','category','due','createdAt'];
  if(strings.some(key=>typeof t[key]!=='string') ||
     !statuses.includes(t.status as Task['status']) ||
     !priorities.includes(t.priority as Task['priority']) ||
     !categories.includes(t.category as string) ||
     !/^\d{4}-\d{2}-\d{2}$/.test(t.due as string) ||
     Number.isNaN(Date.parse(t.createdAt as string)))throw Error('A resposta não corresponde ao contrato de tarefas.');
  return t as unknown as Task;
}
const taskContract:HttpTaskContract = {
 list:()=>({path:'/api/tasks',method:'GET'}),
 create:draft=>({path:'/api/tasks',method:'POST',body:draft}),
 update:(id,draft)=>({path:'/api/tasks/'+encodeURIComponent(id),method:'PUT',body:draft}),
 remove:id=>({path:'/api/tasks/'+encodeURIComponent(id),method:'DELETE'}),
 decodeList:json=>{if(!Array.isArray(json))throw Error('Lista inválida recebida da API.');return json.map(decodeTask);},
 decodeTask,
};

export function createRepository(token:string,onUnauthorized:()=>void):TaskRepository {
 const authFetch:typeof fetch=async(input,init)=>{
   const headers=new Headers(init?.headers);
   headers.set('Authorization','Bearer '+token);
   const result=await globalThis.fetch(input,{...init,headers,cache:'no-store'});
   if(result.status===401)onUnauthorized();
   return result;
 };
 return new HttpTaskRepository(window.location.origin,taskContract,authFetch);
}
