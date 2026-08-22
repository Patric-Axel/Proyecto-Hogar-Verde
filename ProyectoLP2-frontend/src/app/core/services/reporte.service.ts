import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE_URL } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/reportes`;
  ventas() { return this.http.get(`${this.url}/ventas/pdf`, { responseType: 'blob' }); }
  productos() { return this.http.get(`${this.url}/productos-mas-vendidos/pdf`, { responseType: 'blob' }); }
  abrir(pdf: Blob) { const url=URL.createObjectURL(pdf); window.open(url, '_blank'); setTimeout(()=>URL.revokeObjectURL(url), 60000); }
}
