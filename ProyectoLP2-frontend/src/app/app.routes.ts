import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path:'', loadComponent:()=>import('./features/home/home.component').then(m=>m.HomeComponent), title:'Verde Vivo' },
  { path:'catalogo', loadComponent:()=>import('./features/catalogo/catalogo.component').then(m=>m.CatalogoComponent), title:'Catálogo' },
  { path:'producto/:id', loadComponent:()=>import('./features/catalogo/producto-detalle.component').then(m=>m.ProductoDetalleComponent), title:'Detalle del producto' },
  { path:'login', loadComponent:()=>import('./features/auth/login.component').then(m=>m.LoginComponent), title:'Iniciar sesión' },
  { path:'registro', loadComponent:()=>import('./features/auth/registro.component').then(m=>m.RegistroComponent), title:'Crear cuenta' },
  { path:'carrito', canActivate:[authGuard], loadComponent:()=>import('./features/carrito/carrito.component').then(m=>m.CarritoComponent), title:'Carrito' },
  { path:'mis-pedidos', canActivate:[authGuard], loadComponent:()=>import('./features/pedidos/mis-pedidos.component').then(m=>m.MisPedidosComponent), title:'Mis pedidos' },
  { path:'admin/productos', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/productos/producto-list.component').then(m=>m.ProductoListComponent), title:'Productos' },
  { path:'admin/productos/nuevo', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/productos/producto-form.component').then(m=>m.ProductoFormComponent), title:'Nuevo producto' },
  { path:'admin/productos/:id/editar', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/productos/producto-form.component').then(m=>m.ProductoFormComponent), title:'Editar producto' },
  { path:'admin/usuarios', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/usuarios/usuario-list.component').then(m=>m.UsuarioListComponent), title:'Usuarios' },
  { path:'admin/usuarios/nuevo', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/usuarios/usuario-form.component').then(m=>m.UsuarioFormComponent), title:'Nuevo usuario' },
  { path:'admin/usuarios/:id/editar', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/usuarios/usuario-form.component').then(m=>m.UsuarioFormComponent), title:'Editar usuario' },
  { path:'admin/pedidos', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/pedidos/pedido-list.component').then(m=>m.PedidoListComponent), title:'Pedidos' },
  { path:'admin/reportes', canActivate:[adminGuard], loadComponent:()=>import('./features/admin/reportes/reportes.component').then(m=>m.ReportesComponent), title:'Reportes' },
  { path:'**', loadComponent:()=>import('./shared/not-found/not-found.component').then(m=>m.NotFoundComponent), title:'Página no encontrada' }
];
