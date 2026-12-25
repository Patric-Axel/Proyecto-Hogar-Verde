import { expect, test } from '@playwright/test';

test('Dado el sitio activo, cuando se abre inicio, entonces se muestra la tienda', async ({ page }) => {
  const failures: string[] = [];
  page.on('pageerror', error => failures.push(error.message));
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Haz crecer algo hermoso' })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Productos destacados' })).toBeVisible();
  expect(failures).toEqual([]);
});

test('Dado un visitante, cuando abre el catálogo, entonces carga la página pública', async ({ page }) => {
  await page.goto('/catalogo');
  await expect(page.getByRole('heading', { name: 'Catálogo de plantas' })).toBeVisible();
  await expect(page.getByRole('button', { name: 'Buscar' })).toBeVisible();
});

test('Dado un visitante sin sesión, cuando abre pedidos, entonces se redirige al login', async ({ page }) => {
  await page.goto('/mis-pedidos');
  await expect(page).toHaveURL(/\/login$/);
  await expect(page.getByRole('heading', { name: /Iniciar sesión/i })).toBeVisible();
});

test('Dada una ruta desconocida, cuando se navega, entonces se muestra no encontrado', async ({ page }) => {
  await page.goto('/ruta-inexistente-e2e');
  await expect(page.getByText(/La página que buscas no existe/i)).toBeVisible();
});
