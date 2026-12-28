-- Bir kez çalıştırılır. postgres kullanıcısıyla, postgres veritabanına bağlıyken.
CREATE DATABASE teknik_servis;

-- Java uygulaması bu kullanıcıyla bağlanır (yalnız yerel deneme şifresi).
CREATE USER servis_app WITH PASSWORD 'servis123';
