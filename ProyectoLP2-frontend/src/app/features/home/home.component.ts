import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Producto } from '../../core/models/api.models';
import { ProductoService } from '../../core/services/producto.service';
import { ProductoCardComponent } from '../../shared/producto-card/producto-card.component';

@Component({
  imports: [RouterLink, ProductoCardComponent],
  template: `<section class="hero"><div><span>Plantas para cada espacio</span><h1>Haz crecer algo hermoso</h1>
    <p>Explora plantas seleccionadas, controla el inventario y gestiona pedidos desde una experiencia moderna.</p>
    <a class="button" routerLink="/catalogo">Explorar catálogo</a></div></section>
    <section><div class="section-title"><div><small>SELECCIÓN</small><h2>Productos destacados</h2></div></div>
      @if(error()){<p class="alert error">{{error()}}</p>}
      <div class="grid cards">@for(p of productos(); track p.id){<app-producto-card [producto]="p" />}</div></section>`,
  styles: [`.hero{min-height:430px;border-radius:20px;margin:2rem 0;padding:4rem;display:flex;align-items:center;color:white;background:linear-gradient(90deg,#143f30e8,#143f3066),url('/img/banner1.png') center/cover}.hero div{max-width:620px}.hero h1{font-size:clamp(2.5rem,6vw,5rem);margin:.5rem 0}.hero p{font-size:1.15rem;line-height:1.7}.section-title{display:flex;justify-content:space-between;align-items:end;margin:2.5rem 0 1rem}.section-title small{color:#287a55;font-weight:800}@media(max-width:700px){.hero{padding:2rem}}`]
})
export class HomeComponent implements OnInit {
  private service = inject(ProductoService); productos = signal<Producto[]>([]); error = signal('');
  ngOnInit(){ this.service.destacados().subscribe({next:v=>this.productos.set(v),error:e=>this.error.set(e.userMessage)}); }
}
