import { CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CarritoService } from '../../core/services/carrito.service';
import { PedidoService } from '../../core/services/pedido.service';

@Component({
  imports: [CurrencyPipe, RouterLink],
  template: `<div class="page-title"><div><small>COMPRA</small><h1>Carrito</h1></div></div>
    @if(mensaje()){<p class="alert" [class.error]="error()">{{mensaje()}}</p>}
    @if(carrito.items().length){<div class="table-wrap"><table><thead><tr><th>Producto</th><th>Precio</th><th>Stock disponible</th><th>Cantidad</th><th>Subtotal</th><th></th></tr></thead><tbody>
      @for(x of carrito.items();track x.producto.id){<tr><td>{{x.producto.nombre}}</td><td>{{x.producto.precio|currency:'PEN':'S/ '}}</td><td>{{x.producto.cantidad}}</td>
        <td><input class="qty" type="number" min="1" [max]="x.producto.cantidad" step="1" [value]="x.cantidad"
          [class.invalid]="cantidadesInvalidas().has(x.producto.id)" [attr.aria-invalid]="cantidadesInvalidas().has(x.producto.id)"
          (input)="cantidad(x.producto.id,$event)">
          @if(cantidadesInvalidas().has(x.producto.id)){<small class="stock-error">Ingresa una cantidad entre 1 y {{x.producto.cantidad}}.</small>}</td>
        <td>{{x.producto.precio*x.cantidad|currency:'PEN':'S/ '}}</td><td><button class="secondary" (click)="quitar(x.producto.id)">Quitar</button></td></tr>}
      </tbody></table></div><h2>Total: {{carrito.total()|currency:'PEN':'S/ '}}</h2>
      <button [disabled]="confirmando()||hayCantidadesInvalidas()" (click)="confirmar()">{{confirmando()?'Confirmando...':'Confirmar pedido'}}</button>
    }@else{<p>El carrito está vacío. <a routerLink="/catalogo">Explorar catálogo</a></p>}`,
  styles: [`.qty{width:80px}.qty.invalid{border-color:#b3261e;outline:2px solid #b3261e22}.stock-error{display:block;max-width:220px;margin-top:.35rem;color:#8b2424;white-space:normal}`]
})
export class CarritoComponent {
  carrito = inject(CarritoService);
  private pedidos = inject(PedidoService);
  mensaje = signal('');
  error = signal(false);
  confirmando = signal(false);
  cantidadesInvalidas = signal<Set<number>>(new Set());
  hayCantidadesInvalidas = computed(() => this.cantidadesInvalidas().size > 0 ||
    this.carrito.items().some(item => !Number.isInteger(item.cantidad) || item.cantidad < 1 || item.cantidad > item.producto.cantidad));
  cantidad(id: number, event: Event) {
    const input = event.target as HTMLInputElement;
    const cantidad = Number(input.value);
    if (!this.carrito.cantidad(id, cantidad)) {
      this.cantidadesInvalidas.update(ids => new Set(ids).add(id));
      this.error.set(true);
      this.mensaje.set(`La cantidad solicitada supera el stock disponible o es menor a 1. Stock disponible: ${input.max}.`);
      return;
    }
    this.cantidadesInvalidas.update(ids => { const actualizados = new Set(ids); actualizados.delete(id); return actualizados; });
    if (!this.hayCantidadesInvalidas()) { this.error.set(false); this.mensaje.set(''); }
  }
  quitar(id: number) {
    this.carrito.quitar(id);
    this.cantidadesInvalidas.update(ids => { const actualizados = new Set(ids); actualizados.delete(id); return actualizados; });
    if (!this.hayCantidadesInvalidas()) { this.error.set(false); this.mensaje.set(''); }
  }
  confirmar() {
    if (this.hayCantidadesInvalidas()) {
      this.error.set(true);
      this.mensaje.set('Corrige las cantidades inválidas antes de confirmar el pedido.');
      return;
    }
    this.error.set(false);
    this.mensaje.set('');
    this.confirmando.set(true);
    const items = this.carrito.items().map(x => ({ productoId: x.producto.id, cantidad: x.cantidad }));
    this.pedidos.crear({ items }).subscribe({
      next: pedido => {
        this.carrito.vaciar();
        this.confirmando.set(false);
        this.mensaje.set(`Pedido ${pedido.id} registrado correctamente`);
      },
      error: error => {
        this.error.set(true);
        this.confirmando.set(false);
        this.mensaje.set(error.userMessage);
      }
    });
  }
}
