-- Flyway V16: Agregar permisos granulares INVENTORY_READ e INVENTORY_WRITE
--
-- Los usuarios que ya tienen el permiso INVENTORY (acceso total) reciben también
-- INVENTORY_READ e INVENTORY_WRITE para mantener compatibilidad hacia atrás.
-- El permiso INVENTORY original NO se elimina — sigue funcionando.
--
-- Nuevos usuarios pueden recibir:
--   INVENTORY_READ  → solo lectura de stock y movimientos
--   INVENTORY_WRITE → lectura + modificación de stock y catálogo

INSERT INTO user_permissions (user_id, permission)
SELECT up.user_id, 'INVENTORY_READ'
FROM user_permissions up
WHERE up.permission = 'INVENTORY'
  AND NOT EXISTS (
    SELECT 1 FROM user_permissions x
    WHERE x.user_id = up.user_id AND x.permission = 'INVENTORY_READ'
  );

INSERT INTO user_permissions (user_id, permission)
SELECT up.user_id, 'INVENTORY_WRITE'
FROM user_permissions up
WHERE up.permission = 'INVENTORY'
  AND NOT EXISTS (
    SELECT 1 FROM user_permissions x
    WHERE x.user_id = up.user_id AND x.permission = 'INVENTORY_WRITE'
  );
