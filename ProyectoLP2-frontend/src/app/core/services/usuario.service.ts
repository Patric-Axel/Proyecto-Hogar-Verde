import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Usuario, UsuarioRequest } from '../models/api.models';
import { API_BASE_URL } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/usuarios`;
  listar() { return this.http.get<Usuario[]>(this.url); }
  buscar(id: number) { return this.http.get<Usuario>(`${this.url}/${id}`); }
  crear(data: UsuarioRequest) { return this.http.post<Usuario>(this.url, data); }
  actualizar(id: number, data: UsuarioRequest) { return this.http.put<Usuario>(`${this.url}/${id}`, data); }
}
