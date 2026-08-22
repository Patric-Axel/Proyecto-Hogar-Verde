import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
@Component({imports:[RouterLink],template:`<section class="empty"><h1>404</h1><p>La página que buscas no existe.</p><a class="button" routerLink="/">Volver al inicio</a></section>`,styles:[`.empty{text-align:center;padding:7rem 1rem}.empty h1{font-size:6rem;margin:0;color:#174a36}`]})
export class NotFoundComponent{}
