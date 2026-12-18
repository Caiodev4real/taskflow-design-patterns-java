export const statuses = ['pendente','andamento','concluida'] as const;
export const priorities = ['baixa','media','alta'] as const;
export type Status = typeof statuses[number];
export type Priority = typeof priorities[number];
export type Task = { id: string; title: string; description: string; status: Status; priority: Priority; category: string; due: string; createdAt: string };
export type Draft = Omit<Task,'id'|'createdAt'>;
export const statusLabels: Record<Status,string> = {pendente:'A fazer', andamento:'Em andamento', concluida:'Concluídas'};
export const priorityLabels: Record<Priority,string> = {baixa:'Baixa',media:'Média',alta:'Alta'};
export const categories = ['Trabalho','Estudos','Pessoal','Projetos'];
export function dateKey(date = new Date()) {return [date.getFullYear(),String(date.getMonth()+1).padStart(2,'0'),String(date.getDate()).padStart(2,'0')].join('-');}
export function relativeDate(delta:number) {const d=new Date();d.setDate(d.getDate()+delta);return dateKey(d);}
export function formatDate(value:string) {if(!value)return 'Sem prazo';if(value===dateKey())return 'Hoje';if(value===relativeDate(1))return 'Amanhã';return new Intl.DateTimeFormat('pt-BR',{day:'2-digit',month:'short'}).format(new Date(value+'T12:00:00')).replace('.','');}
export function stats(tasks:Task[]) {const done=tasks.filter(t=>t.status==='concluida').length;return {total:tasks.length,done,active:tasks.filter(t=>t.status==='andamento').length,overdue:tasks.filter(t=>t.status!=='concluida'&&t.due!==''&&t.due<dateKey()).length,percent:tasks.length?Math.round(done/tasks.length*100):0};}
export function filterTasks(tasks:Task[],query:string,category:string,priority:string) {const q=query.trim().toLocaleLowerCase('pt-BR');return tasks.filter(t=>(!q||[t.title,t.description,t.category].some(x=>x.toLocaleLowerCase('pt-BR').includes(q)))&&(category==='Todas'||t.category===category)&&(priority==='Todas'||t.priority===priority));}
export function seed():Task[] {
 const items:[string,string,Status,Priority,string,number][]=[
 ['Revisar endpoints da API','Conferir os contratos e as respostas do backend Java.','pendente','alta','Projetos',1],
 ['Estudar Spring Security','Revisar autenticação, filtros e autorização.','pendente','media','Estudos',2],
 ['Organizar semana','Definir prioridades e reservar horários de foco.','pendente','baixa','Pessoal',4],
 ['Desenvolver interface do TaskFlow','Estruturar componentes e integrar as telas principais.','andamento','alta','Projetos',0],
 ['Revisar consultas SQL','Praticar JOINs e consultas com agregações.','andamento','media','Estudos',3],
 ['Atualizar documentação','Registrar instruções de execução e arquitetura.','concluida','media','Projetos',-1],
 ['Planejar prospecção','Organizar a lista de leads da próxima semana.','concluida','baixa','Trabalho',-2],
 ];
 return items.map(([title,description,status,priority,category,delta],i)=>({id:'demo-'+i,title,description,status,priority,category,due:relativeDate(delta),createdAt:new Date().toISOString()}));
}
export function validateDraft(d:Draft) {if(!d.title.trim())throw Error('Informe o título da tarefa.');if(!d.due)throw Error('Informe a data de vencimento.');if(!statuses.includes(d.status)||!priorities.includes(d.priority)||!categories.includes(d.category))throw Error('Verifique os campos da tarefa.');return {...d,title:d.title.trim(),description:d.description.trim()};}
