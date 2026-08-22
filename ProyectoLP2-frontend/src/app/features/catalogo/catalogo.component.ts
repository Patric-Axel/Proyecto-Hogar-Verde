import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Catalogo, Producto } from '../../core/models/api.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { ProductoService } from '../../core/services/producto.service';
import { ProductoCardComponent } from '../../shared/producto-card/producto-card.component';

@Component({ imports:[FormsModule,ProductoCardComponent], template:`
  <div class="page-title"><div><small>TIENDA</small><h1>Catálogo de plantas</h1></div></div>
  <form class="filters" (ngSubmit)="buscar()"><input name="nombre" [(ngModel)]="nombre" placeholder="Buscar por nombre">
    <select name="categoria" [(ngModel)]="categoria"><option [ngValue]="undefined">Todas las categorías</option>
      @for(c of categorias();track c.id){<option [ngValue]="c.id">{{c.nombre}}</option>}</select>
    <button>Buscar</button><button type="button" class="secondary" (click)="limpiar()">Limpiar</button></form>
  @if(error()){<p class="alert error">{{error()}}</p>}
  <p>{{productos().length}} productos encontrados</p>
  <div class="grid cards">@for(p of productos();track p.id){<app-producto-card [producto]="p"/>}@empty{<p>No se encontraron productos.</p>}</div>`,
  styles:[`.filters{display:grid;grid-template-columns:2fr 1fr auto auto;gap:.75rem;margin-bottom:1.5rem}@media(max-width:700px){.filters{grid-template-columns:1fr}}`]
})
export class CatalogoComponent implements OnInit {
  private productosApi=inject(ProductoService); private catalogos=inject(CatalogoService);
  productos=signal<Producto[]>([]); categorias=signal<Catalogo[]>([]); error=signal(''); nombre=''; categoria?:number;
  ngOnInit(){this.buscar();this.catalogos.categorias().subscribe(v=>this.categorias.set(v));}
  buscar(){this.error.set('');this.productosApi.listar(this.nombre,this.categoria).subscribe({next:v=>this.productos.set(v),error:e=>this.error.set(e.userMessage)});}
  limpiar(){this.nombre='';this.categoria=undefined;this.buscar();}
}
