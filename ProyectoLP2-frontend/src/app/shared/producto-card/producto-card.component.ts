import { CurrencyPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Producto } from '../../core/models/api.models';
import { productImage } from '../../core/config/api.config';

@Component({
  selector: 'app-producto-card', imports: [CurrencyPipe, RouterLink],
  template: `<article class="card"><img [src]="imagen()" [alt]="producto().nombre">
    <div><small>{{producto().categoria}}</small><h3>{{producto().nombre}}</h3>
      <p>{{producto().descripcion}}</p><strong>{{producto().precio | currency:'PEN':'S/ '}}</strong>
      <span>Stock: {{producto().cantidad}}</span><a class="button" [routerLink]="['/producto', producto().id]">Ver detalle</a></div></article>`,
  styles: [`.card{height:100%;overflow:hidden;background:white;border:1px solid #dce5df;border-radius:14px;box-shadow:0 6px 24px #1232}.card img{width:100%;height:210px;object-fit:cover;background:#edf5ef}.card div{padding:1rem}.card p{min-height:3rem;color:#53645a}.card strong,.card span{display:block;margin:.45rem 0}.card small{color:#287a55}.button{display:inline-block;margin-top:.6rem}`]
})
export class ProductoCardComponent {
  producto = input.required<Producto>();
  imagen = () => productImage(this.producto().imagen);
}
