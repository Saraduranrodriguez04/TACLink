-- Bucket de imágenes TAC en Supabase Storage.
-- Ejecutar UNA vez en supabase.com -> SQL Editor -> New query -> pegar -> Run.

-- 1) Bucket "tac" público para LECTURA (la app muestra las imágenes con su URL pública).
insert into storage.buckets (id, name, public)
values ('tac', 'tac', true)
on conflict (id) do nothing;

-- 2) Permitir que la app SUBA imágenes a ese bucket (solo a "tac", solo insertar:
--    no puede borrar ni sobrescribir).
create policy "tac: la app puede subir imagenes"
on storage.objects for insert
to anon, authenticated
with check (bucket_id = 'tac');

-- Nota para la memoria (limitación del MVP): la clave "anon" va dentro de la app, así que
-- cualquiera que la extraiga podría subir archivos al bucket. En la versión con backend,
-- la subida pasará por FastAPI, que verifica el token de Firebase Auth del radiólogo.
