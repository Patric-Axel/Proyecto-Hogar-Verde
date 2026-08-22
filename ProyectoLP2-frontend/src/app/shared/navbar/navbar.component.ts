import { Component, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { CarritoService } from '../../core/services/carrito.service';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  template: `<header><nav><a class="brand" routerLink="/">Hogar Verde</a>
    <button class="menu" type="button" (click)="abierto.set(!abierto())">Menú</button>
    <div class="links" [class.open]="abierto()">
      @if(auth.usuario();as usuario){<span class="saludo">Hola, {{usuario.nombre}}</span>}
      <a routerLink="/catalogo" routerLinkActive="active" (click)="cerrar()">Catálogo</a>
      @if(auth.usuario()?.rolId===1){
        <a routerLink="/admin/productos" routerLinkActive="active">Productos</a>
        <a routerLink="/admin/usuarios" routerLinkActive="active">Usuarios</a>
        <a routerLink="/admin/pedidos" routerLinkActive="active">Pedidos</a>
        <a routerLink="/admin/reportes" routerLinkActive="active">Reportes</a>
      }
      @if(auth.usuario()){
        <a routerLink="/mis-pedidos" routerLinkActive="active">Mis pedidos</a>
        <a routerLink="/carrito" routerLinkActive="active">Carrito ({{carrito.unidades()}})</a>
        <button class="link-button" (click)="salir()">Salir</button>
      }@else{
        <a routerLink="/login" routerLinkActive="active">Ingresar</a>
        <a routerLink="/registro" routerLinkActive="active">Registrarse</a>
      }
    </div></nav></header>`,
  styles: [`header{background:#174a36;color:white;position:sticky;top:0;z-index:10}nav{max-width:1180px;margin:auto;padding:1rem;display:flex;justify-content:space-between;align-items:center}.brand{font-size:1.25rem;font-weight:800}.links{display:flex;gap:1rem;align-items:center;flex-wrap:wrap}.saludo{font-weight:700;color:#d8f0e1;padding-right:.25rem;border-right:1px solid #ffffff55}a{color:white;text-decoration:none}.active{color:#bce5cc}.link-button,.menu{padding:0;background:transparent;color:white}.menu{display:none;border:1px solid #ffffff55;padding:.45rem .7rem}@media(max-width:800px){nav{align-items:flex-start;flex-wrap:wrap}.menu{display:block}.links{display:none;flex-basis:100%;flex-direction:column;align-items:flex-start;margin-top:1rem}.links.open{display:flex}.saludo{border-right:0;border-bottom:1px solid #ffffff55;padding-bottom:.6rem}}`]
})
export class NavbarComponent implements OnInit {
  auth = inject(AuthService);
  carrito = inject(CarritoService);
  private router = inject(Router);
  abierto = signal(false);
  ngOnInit() { this.auth.me().subscribe({ next: u => this.auth.guardar(u), error: () => this.auth.limpiar() }); }
  cerrar() { this.abierto.set(false); }
  salir() {
    this.auth.limpiar();
    this.carrito.vaciar();
    this.auth.logout().subscribe({ next: () => this.router.navigateByUrl('/'), error: () => this.router.navigateByUrl('/') });
    this.cerrar();
  }
}
