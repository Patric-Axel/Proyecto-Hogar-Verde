import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Producto, ProductoRequest } from '../models/api.models';
import { API_BASE_URL } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/productos`;
  listar(nombre = '', categoriaId?: number): Observable<Producto[]> {
    let params = new HttpParams();
    if (nombre.trim()) params = params.set('nombre', nombre.trim());
    if (categoriaId) params = params.set('categoriaId', categoriaId);
    return this.http.get<Producto[]>(this.url, { params });
  }
  destacados() { return this.http.get<Producto[]>(`${this.url}/destacados`); }
  buscar(id: number) { return this.http.get<Producto>(`${this.url}/${id}`); }
  crear(data: ProductoRequest) { return this.http.post<Producto>(this.url, data); }
  actualizar(id: number, data: ProductoRequest) { return this.http.put<Producto>(`${this.url}/${id}`, data); }
}
