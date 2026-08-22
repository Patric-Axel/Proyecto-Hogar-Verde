import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Catalogo } from '../models/api.models';
import { API_BASE_URL } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class CatalogoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/catalogos`;
  categorias() { return this.http.get<Catalogo[]>(`${this.url}/categorias`); }
  estados() { return this.http.get<Catalogo[]>(`${this.url}/estados`); }
  roles() { return this.http.get<Catalogo[]>(`${this.url}/roles`); }
  proveedores() { return this.http.get<Catalogo[]>(`${this.url}/proveedores`); }
  estadosPedido() { return this.http.get<Catalogo[]>(`${this.url}/estados-pedido`); }
}
