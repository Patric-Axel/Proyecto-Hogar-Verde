import { Component, inject, signal } from '@angular/core';
import { ReporteService } from '../../../core/services/reporte.service';

@Component({template:`<div class="page-title"><div><small>ADMINISTRACIÓN</small><h1>Reportes</h1></div></div>
  @if(error()){<p class="alert error">{{error()}}</p>}<div class="grid report-grid"><article class="panel"><h2>Reporte de ventas</h2><p>Genera el documento PDF con la información consolidada de ventas.</p><button (click)="ventas()">Abrir PDF</button></article>
  <article class="panel"><h2>Productos más vendidos</h2><p>Consulta el ranking de productos utilizando el reporte Jasper.</p><button (click)="productos()">Abrir PDF</button></article></div>`,styles:[`.report-grid{grid-template-columns:repeat(2,1fr)}.icon{font-size:3rem}@media(max-width:700px){.report-grid{grid-template-columns:1fr}}`]})
export class ReportesComponent {private api=inject(ReporteService);error=signal('');ventas(){this.api.ventas().subscribe({next:v=>this.api.abrir(v),error:e=>this.error.set(e.userMessage)});}productos(){this.api.productos().subscribe({next:v=>this.api.abrir(v),error:e=>this.error.set(e.userMessage)});}}
