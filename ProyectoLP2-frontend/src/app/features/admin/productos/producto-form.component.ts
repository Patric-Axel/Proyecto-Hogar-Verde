import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Catalogo, ProductoRequest } from '../../../core/models/api.models';
import { CatalogoService } from '../../../core/services/catalogo.service';
import { ProductoService } from '../../../core/services/producto.service';

@Component({imports:[ReactiveFormsModule,RouterLink],template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>{{id?'Editar':'Nuevo'}} producto</h1></div></div>
  @if(mensaje()){<p class="alert" [class.error]="error()">{{mensaje()}}</p>}
  <form class="panel form-grid" [formGroup]="form" (ngSubmit)="guardar()">
    <label>Nombre<input formControlName="nombre"></label><label>Descripción<input formControlName="descripcion"></label>
    <label>Precio<input type="number" step="0.01" formControlName="precio"></label><label>Stock<input type="number" formControlName="cantidad"></label>
    <label>Estado<select formControlName="estadoId">@for(x of estados();track x.id){<option [value]="x.id">{{x.nombre}}</option>}</select></label>
    <label>Categoría<select formControlName="categoriaId">@for(x of categorias();track x.id){<option [value]="x.id">{{x.nombre}}</option>}</select></label>
    <label>Proveedor<select formControlName="proveedorId">@for(x of proveedores();track x.id){<option [value]="x.id">{{x.nombre}}</option>}</select></label>
    <label>Nombre de imagen<input formControlName="imagen" placeholder="aloe-vera.png"></label>
    <div class="actions"><button [disabled]="form.invalid||guardando()">Guardar</button><a class="button secondary" routerLink="/admin/productos">Cancelar</a></div>
  </form>`,styles:[`.actions{display:flex;gap:.8rem;align-items:center;grid-column:1/-1}`]})
export class ProductoFormComponent implements OnInit {
  private fb=inject(FormBuilder);private api=inject(ProductoService);private cats=inject(CatalogoService);private route=inject(ActivatedRoute);private router=inject(Router);
  id=Number(this.route.snapshot.paramMap.get('id'))||0;categorias=signal<Catalogo[]>([]);proveedores=signal<Catalogo[]>([]);estados=signal<Catalogo[]>([]);mensaje=signal('');error=signal(false);guardando=signal(false);
  form=this.fb.nonNullable.group({nombre:['',[Validators.required,Validators.maxLength(100)]],descripcion:['',[Validators.required,Validators.maxLength(100)]],precio:[0,[Validators.required,Validators.min(.01)]],cantidad:[0,[Validators.required,Validators.min(0)]],estadoId:[1,Validators.required],categoriaId:[0,Validators.required],proveedorId:[0,Validators.required],imagen:['']});
  ngOnInit(){forkJoin({categorias:this.cats.categorias(),proveedores:this.cats.proveedores(),estados:this.cats.estados()}).subscribe(v=>{this.categorias.set(v.categorias);this.proveedores.set(v.proveedores);this.estados.set(v.estados)});if(this.id)this.api.buscar(this.id).subscribe(p=>this.form.patchValue(p));}
  guardar(){if(this.form.invalid)return;this.guardando.set(true);const request=this.form.getRawValue() as ProductoRequest;const call=this.id?this.api.actualizar(this.id,request):this.api.crear(request);call.subscribe({next:()=>this.router.navigateByUrl('/admin/productos'),error:e=>{this.error.set(true);this.mensaje.set(e.userMessage);this.guardando.set(false)}});}
}
