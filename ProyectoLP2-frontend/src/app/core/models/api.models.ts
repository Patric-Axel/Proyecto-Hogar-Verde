export interface Catalogo { id: number; nombre: string; }

export interface Producto {
  id: number; nombre: string; descripcion: string; precio: number; cantidad: number;
  estadoId: number; estado: string; categoriaId: number; categoria: string;
  proveedorId: number; proveedor: string; imagen?: string;
}

export interface ProductoRequest {
  nombre: string; descripcion: string; precio: number; cantidad: number;
  estadoId: number; categoriaId: number; proveedorId: number; imagen?: string;
}

export interface Usuario {
  id: number; nombre: string; apellido?: string; correo: string; rolId: number;
  rol: string; estadoId: number; estado: string; fechaRegistro: string;
}

export interface UsuarioRequest {
  nombre: string; apellido?: string; correo: string; contrasena: string | null;
  rolId: number; estadoId: number;
}

export interface PedidoItemRequest { productoId: number; cantidad: number; }
export interface PedidoRequest { items: PedidoItemRequest[]; }
export interface PedidoItem { productoId: number; producto: string; cantidad: number; precioUnitario: number; subtotal: number; }
export interface Pedido { id: number; fecha: string; usuarioId: number; usuario: string; usuarioApellido?: string; usuarioCorreo?: string; estadoId: number; estado: string; total: number; items: PedidoItem[]; }
export interface ApiError { status: number; message: string; fieldErrors?: Record<string, string>; }
export interface LoginRequest { correo: string; contrasena: string; }
export interface RegistroRequest { nombre: string; apellido?: string; correo: string; contrasena: string; }
