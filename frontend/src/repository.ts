import {seed,validateDraft} from './tasks.ts';
import type {Task,Draft} from './tasks.ts';
// A UI depende apenas deste contrato interno, não de rotas HTTP.
export interface TaskRepository {
 list(): Promise<Task[]>;
 create(draft:Draft): Promise<Task>;
 update(id:string,draft:Draft): Promise<Task>;
 remove(id:string): Promise<void>;
}
const STORAGE='taskflow-java:v1';
export class LocalTaskRepository implements TaskRepository {
 private storage:Storage;
 constructor(storage:Storage = window.localStorage) {this.storage=storage;}
 async list():Promise<Task[]> {
  const raw=this.storage.getItem(STORAGE);
  if(raw!==null) return JSON.parse(raw) as Task[];
  const tasks=seed();this.write(tasks);return tasks;
 }
 private write(tasks:Task[]) {this.storage.setItem(STORAGE,JSON.stringify(tasks));}
 async create(draft:Draft) {
  const task:Task={...validateDraft(draft),id:crypto.randomUUID(),createdAt:new Date().toISOString()};
  this.write([task,...await this.list()]);return task;
 }
 async update(id:string,draft:Draft) {
  const tasks=await this.list();const old=tasks.find(t=>t.id===id);
  if(!old)throw Error('Tarefa não encontrada.');
  const task={...old,...validateDraft(draft)};this.write(tasks.map(t=>t.id===id?task:t));return task;
 }
 async remove(id:string) {this.write((await this.list()).filter(t=>t.id!==id));}
}

