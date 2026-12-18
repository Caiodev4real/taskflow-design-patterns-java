import type {TaskRepository} from './repository.ts';
import type {Task,Draft} from './tasks.ts';
export type RequestSpec = {path:string; method:string; body?:unknown;headers?:Record<string,string>};
// Contrato a preencher com os Controllers/DTOs reais. Nenhuma rota presumida.
export interface HttpTaskContract {
 list(): RequestSpec;
 create(draft:Draft): RequestSpec;
 update(id:string,draft:Draft): RequestSpec;
 remove(id:string): RequestSpec;
 decodeList(json:unknown): Task[];
 decodeTask(json:unknown): Task;
}
export class HttpTaskRepository implements TaskRepository {
 private base:URL;
 private contract:HttpTaskContract;
 private request:typeof fetch;
 constructor(baseUrl:string,contract:HttpTaskContract,request:typeof fetch=globalThis.fetch.bind(globalThis)){
  this.base=new URL(baseUrl.endsWith('/')?baseUrl:baseUrl+'/');
  if(!['http:','https:'].includes(this.base.protocol))throw Error('URL inválida.');
  this.contract=contract;this.request=request;
 }
 private async send(spec:RequestSpec):Promise<unknown>{
  const url=new URL(spec.path,this.base);
  if(url.origin!==this.base.origin)throw Error('A rota precisa pertencer ao backend configurado.');
  const headers=new Headers(spec.headers);headers.set('Accept','application/json');
  if(spec.body!==undefined)headers.set('Content-Type','application/json');
  const response=await this.request(url,{method:spec.method,headers,body:spec.body===undefined?undefined:JSON.stringify(spec.body)});
  if(!response.ok)throw Error('Falha na API (HTTP '+response.status+').');
  const body=await response.text();
  return body?JSON.parse(body):undefined;
 }
 async list(){return this.contract.decodeList(await this.send(this.contract.list()));}
 async create(draft:Draft){return this.contract.decodeTask(await this.send(this.contract.create(draft)));}
 async update(id:string,draft:Draft){return this.contract.decodeTask(await this.send(this.contract.update(id,draft)));}
 async remove(id:string){await this.send(this.contract.remove(id));}
}
