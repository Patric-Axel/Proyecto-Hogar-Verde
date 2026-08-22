import { computed, Injectable, signal } from '@angular/core';
import { Producto } from '../models/api.models';
export interface CarritoItem { producto: Producto; cantidad: number; }
@Injectable({providedIn:'root'})
export class CarritoService {
  private readonly storageKey='verde-vivo-carrito'; items=signal<CarritoItem[]>(this.leer());
  unidades=computed(()=>this.items().reduce((t,x)=>t+x.cantidad,0));
  agregar(p:Producto){if(p.cantidad<1||p.estadoId!==1)return false;let agregado=false;this.actualizar(xs=>{const actual=xs.find(x=>x.producto.id===p.id);if(actual&&actual.cantidad>=p.cantidad)return xs;agregado=true;return actual?xs.map(x=>x.producto.id===p.id?{...x,cantidad:x.cantidad+1}:x):[...xs,{producto:p,cantidad:1}]});return agregado;}
  cantidad(id:number,n:number){const item=this.items().find(x=>x.producto.id===id);if(!item||!Number.isInteger(n)||n<1||n>item.producto.cantidad)return false;this.actualizar(xs=>xs.map(x=>x.producto.id===id?{...x,cantidad:n}:x));return true;}
  quitar(id:number){this.actualizar(xs=>xs.filter(x=>x.producto.id!==id));} vaciar(){this.items.set([]);this.persistir();}
  total(){return this.items().reduce((t,x)=>t+x.producto.precio*x.cantidad,0);}
  private actualizar(fn:(xs:CarritoItem[])=>CarritoItem[]){this.items.update(fn);this.persistir();}
  private persistir(){localStorage.setItem(this.storageKey,JSON.stringify(this.items()));}
  private leer():CarritoItem[]{try{return JSON.parse(localStorage.getItem(this.storageKey)||'[]')}catch{return [];}}
}
