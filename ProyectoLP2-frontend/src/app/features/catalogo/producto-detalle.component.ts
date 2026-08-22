import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Producto } from '../../core/models/api.models';
import { ProductoService } from '../../core/services/producto.service';
import { CarritoService } from '../../core/services/carrito.service';
import { productImage } from '../../core/config/api.config';

@Component({
  imports: [CurrencyPipe, RouterLink],
  template: `<a routerLink="/catalogo">← Volver al catálogo</a>
    @if(producto();as p){<section class="detail"><img [src]="imagen(p.imagen)" [alt]="p.nombre"><div>
      <small>{{p.categoria}}</small><h1>{{p.nombre}}</h1><p>{{p.descripcion}}</p><h2>{{p.precio|currency:'PEN':'S/ '}}</h2>
      <dl><dt>Proveedor</dt><dd>{{p.proveedor}}</dd><dt>Estado</dt><dd>{{p.estado}}</dd><dt>Stock</dt><dd>{{p.cantidad}}</dd></dl>
      <button [disabled]="p.cantidad<1" (click)="agregar(p)">Agregar al carrito</button></div></section>}
    @if(mensaje()){<div class="toast" role="status">{{mensaje()}}</div>}
    @if(error()){<p class="alert error">{{error()}}</p>}`,
  styles: [`.detail{display:grid;grid-template-columns:1fr 1fr;gap:3rem;margin:2rem 0}.detail img{width:100%;max-height:520px;object-fit:cover;border-radius:18px}.detail h1{font-size:3rem}.detail p{font-size:1.1rem;line-height:1.7}dt{font-weight:700}dd{margin:0 0 1rem}.toast{position:fixed;right:1.5rem;bottom:1.5rem;z-index:20;max-width:360px;padding:1rem 1.25rem;border-radius:10px;background:#174a36;color:white;box-shadow:0 8px 28px #102e2366}@media(max-width:700px){.detail{grid-template-columns:1fr}.toast{left:1rem;right:1rem}}`]
})
export class ProductoDetalleComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private api = inject(ProductoService);
  private carrito = inject(CarritoService);
  private temporizador?: ReturnType<typeof setTimeout>;
  producto = signal<Producto | null>(null);
  error = signal('');
  mensaje = signal('');
  imagen = productImage;
  ngOnInit() { this.api.buscar(Number(this.route.snapshot.paramMap.get('id'))).subscribe({ next: v => this.producto.set(v), error: e => this.error.set(e.userMessage) }); }
  agregar(producto: Producto) {
    if (!this.carrito.agregar(producto)) return;
    this.mensaje.set(`${producto.nombre} fue agregado al carrito`);
    clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => this.mensaje.set(''), 3000);
  }
}
