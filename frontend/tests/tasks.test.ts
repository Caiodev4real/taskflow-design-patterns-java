import {test} from 'node:test';
import assert from 'node:assert/strict';
import {LocalTaskRepository} from '../src/repository.ts';
import {HttpTaskRepository} from '../src/httpRepository.ts';
import {filterTasks,stats,relativeDate,seed} from '../src/tasks.ts';
import type {Draft} from '../src/tasks.ts';
const draft:Draft={title:' Nova ',description:'Teste',status:'pendente',priority:'alta',category:'Projetos',due:relativeDate(1)};
function memoryStorage():Storage {
 const data=new Map<string,string>();
 return {get length(){return data.size;},clear:()=>data.clear(),getItem:k=>data.get(k)??null,key:i=>[...data.keys()][i]??null,removeItem:k=>void data.delete(k),setItem:(k,v)=>void data.set(k,v)};
}
test('indicadores e filtros',()=>{const tasks=seed();assert.equal(stats(tasks).total,7);assert.equal(stats(tasks).done,2);assert.equal(filterTasks(tasks,'spring','Estudos','media').length,1);assert.equal(stats([]).percent,0);});
test('CRUD, alteração de status e persistência',async()=>{const storage=memoryStorage();const repo=new LocalTaskRepository(storage);const original=await repo.list();const task=await repo.create(draft);assert.equal(task.title,'Nova');assert.equal((await repo.list()).length,original.length+1);await repo.update(task.id,{...draft,status:'concluida'});assert.equal((await new LocalTaskRepository(storage).list()).find(t=>t.id===task.id)?.status,'concluida');await repo.remove(task.id);assert.equal((await repo.list()).length,original.length);});
test('campos inválidos não são gravados',async()=>{const repo=new LocalTaskRepository(memoryStorage());await assert.rejects(repo.create({...draft,title:' '}));await assert.rejects(repo.create({...draft,due:''}));await assert.rejects(repo.update('inexistente',draft));});
test('adaptador HTTP usa somente contrato injetado, propaga erro',async()=>{const task={...draft,id:'1',createdAt:'2026-12-18'};const calls:string[]=[];const repo=new HttpTaskRepository('http://example.test/',{list:()=>({path:'test-only',method:'GET'}),create:()=>({path:'test-only',method:'POST',body:draft}),update:()=>({path:'test-only',method:'PATCH',body:draft}),remove:()=>({path:'test-only',method:'DELETE'}),decodeList:j=>j as typeof task[],decodeTask:j=>j as typeof task},async(input,init)=>{calls.push(String(input)+' '+init?.method);return new Response(init?.method==='GET'?JSON.stringify([task]):JSON.stringify(task),{status:init?.method==='DELETE'?500:200});});assert.equal((await repo.list())[0].id,'1');assert.equal((await repo.create(draft)).id,'1');assert.match(calls[0],/test-only GET/);await assert.rejects(repo.remove('1'),/HTTP 500/);});
