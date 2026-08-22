import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { LoginRequest, RegistroRequest, Usuario } from '../models/api.models';
import { API_BASE_URL } from '../config/api.config';

@Injectable({providedIn:'root'})
export class AuthService {
  private http=inject(HttpClient); private url=`${API_BASE_URL}/auth`;
  usuario=signal<Usuario|null>(null);
  login(data:LoginRequest){return this.http.post<Usuario>(`${this.url}/login`,data);}
  registro(data:RegistroRequest){return this.http.post<Usuario>(`${this.url}/register`,data);}
  me(){return this.http.get<Usuario>(`${this.url}/me`);}
  guardar(u:Usuario){this.usuario.set(u);}
  limpiar(){this.usuario.set(null);}
  logout(){return this.http.post<void>(`${this.url}/logout`,null);}
}
