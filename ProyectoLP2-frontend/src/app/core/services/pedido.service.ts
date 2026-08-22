import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Pedido, PedidoRequest } from '../models/api.models';
import { API_BASE_URL } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/pedidos`;
  listar() { return this.http.get<Pedido[]>(this.url); }
  propios() { return this.http.get<Pedido[]>(`${this.url}/mis-pedidos`); }
  buscar(id: number) { return this.http.get<Pedido>(`${this.url}/${id}`); }
  crear(data: PedidoRequest) { return this.http.post<Pedido>(this.url, data); }
  cambiarEstado(id: number, estadoId: number) {
    return this.http.patch<Pedido>(`${this.url}/${id}/estado`, null, { params: new HttpParams().set('estadoId', estadoId) });
  }
}
