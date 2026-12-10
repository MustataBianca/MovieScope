import os
import requests
import pandas as pd
import time
import numpy as np
import urllib.parse
import bcrypt
from sqlalchemy import create_engine, text
from dotenv import load_dotenv

load_dotenv()
api_token = os.getenv("API_TOKEN")

headers = {
    "accept": "application/json",
    "Authorization": f"Bearer {api_token}"
}

print("1. Preluare genuri oficiale...")
url_genres = "https://api.themoviedb.org/3/genre/movie/list"
response_genres = requests.get(url_genres, headers=headers, params={"language": "en-US"})
df_genuri = pd.DataFrame(response_genres.json()["genres"])
df_genuri = df_genuri.rename(columns={'id': 'id', 'name': 'nume'})

print("2. Preluare lista filme populare (primele 25 pagini = 500 filme)...")
url_movies = "https://api.themoviedb.org/3/movie/popular"
lista_filme_baza = []

for page in range(1, 26):
    params = {"language": "en-US", "page": page}
    response = requests.get(url_movies, headers=headers, params=params)
    if response.ok:
        lista_filme_baza.extend(response.json()["results"])
    else:
        print(f"Eroare la pagina {page}.")
        break
    time.sleep(0.1)

print("3. Preluare Colectii, Recenzii si Utilizatori...")
dict_colectii = {}
dict_utilizatori = {}
lista_recenzii = []
mapare_filme_genuri = []
lista_finala_filme = []

# Adaugam cele 3 conturi de test obligatorii (parola pentru toate: Parola123!)
parola_hash = bcrypt.hashpw("Parola123!".encode('utf-8'), bcrypt.gensalt(rounds=10)).decode('utf-8')

conturi_test = [
    {"id": 1, "nume_utilizator": "admin", "email": "admin@moviescope.ro", "parola_criptata": parola_hash, "rol": "ADMINISTRATOR", "este_import_tmdb": False},
    {"id": 2, "nume_utilizator": "moderator", "email": "moderator@moviescope.ro", "parola_criptata": parola_hash, "rol": "MODERATOR", "este_import_tmdb": False},
    {"id": 3, "nume_utilizator": "utilizator", "email": "user@moviescope.ro", "parola_criptata": parola_hash, "rol": "UTILIZATOR", "este_import_tmdb": False},
]

for cont in conturi_test:
    dict_utilizatori[cont["nume_utilizator"]] = cont

contor_id_utilizator = 4
contor_id_recenzie = 1

for movie in lista_filme_baza:
    id_film = movie['id']
    
    for g_id in movie.get('genre_ids', []):
        mapare_filme_genuri.append({'id_film': id_film, 'id_gen': g_id})
    
    details_url = f"https://api.themoviedb.org/3/movie/{id_film}"
    resp_details = requests.get(details_url, headers=headers)
    
    id_colectie = None
    if resp_details.ok:
        details = resp_details.json()
        collection = details.get("belongs_to_collection")
        if collection:
            id_colectie = collection["id"]
            if id_colectie not in dict_colectii:
                dict_colectii[id_colectie] = {
                    "id": id_colectie,
                    "nume": collection.get("name"),
                    "cale_poster": collection.get("poster_path")
                }
    time.sleep(0.1)
    
    reviews_url = f"https://api.themoviedb.org/3/movie/{id_film}/reviews"
    resp_reviews = requests.get(reviews_url, headers=headers)
    
    if resp_reviews.ok:
        reviews_data = resp_reviews.json().get("results", [])
        for rev in reviews_data:
            author_details = rev.get("author_details", {})
            nume_utilizator = author_details.get("username")
            
            if nume_utilizator not in dict_utilizatori:
                dict_utilizatori[nume_utilizator] = {
                    "id": contor_id_utilizator,
                    "nume_utilizator": nume_utilizator,
                    "email": None,
                    "parola_criptata": None,
                    "rol": "UTILIZATOR",
                    "este_import_tmdb": True
                }
                contor_id_utilizator += 1
            
            # Convertim nota TMDB (1-10) in stele (1-5); default 4 daca nu are nota
            rating_tmdb = author_details.get("rating")
            if rating_tmdb is not None:
                stele = max(1, min(5, round(float(rating_tmdb) / 2)))
            else:
                stele = 4

            lista_recenzii.append({
                "id": contor_id_recenzie,
                "id_film": id_film,
                "id_utilizator": dict_utilizatori[nume_utilizator]["id"],
                "numar_stele": stele,
                "continut": rev["content"],
                "status": "APROBAT",
                "data_creare": rev["created_at"]
            })
            contor_id_recenzie += 1
    time.sleep(0.1)

    rel_date = movie.get('release_date') or None

    lista_finala_filme.append({
        'id': id_film,
        'titlu': movie['title'],
        'data_lansare': rel_date,
        'descriere': movie.get('overview'),
        'medie_note': movie.get('vote_average'),
        'numar_note': movie.get('vote_count'),
        'id_colectie': id_colectie
    })

df_filme = pd.DataFrame(lista_finala_filme).drop_duplicates(subset=['id'])
df_colectii = pd.DataFrame(list(dict_colectii.values()))
df_utilizatori = pd.DataFrame(list(dict_utilizatori.values()))
df_recenzii = pd.DataFrame(lista_recenzii).drop_duplicates(subset=['id'])
df_filme_genuri = pd.DataFrame(mapare_filme_genuri).drop_duplicates(subset=['id_film', 'id_gen'])

if not df_recenzii.empty:
    df_recenzii['data_creare'] = pd.to_datetime(df_recenzii['data_creare'], errors='coerce').dt.strftime('%Y-%m-%d %H:%M:%S')
df_filme['data_lansare'] = pd.to_datetime(df_filme['data_lansare'], errors='coerce').dt.strftime('%Y-%m-%d')

for df in [df_filme, df_colectii, df_utilizatori, df_recenzii, df_filme_genuri]:
    if not df.empty:
        df.replace({np.nan: None, 'NaT': None}, inplace=True)

print("\n5. Creare structura SQL in Azure...")
db_server = os.getenv("DB_SERVER")
db_name = os.getenv("DB_NAME")
db_user = os.getenv("DB_USER")
db_password = os.getenv("DB_PASSWORD")

params_db = urllib.parse.quote_plus(
    f"DRIVER={{ODBC Driver 17 for SQL Server}};"
    f"SERVER={db_server};"
    f"DATABASE={db_name};"
    f"UID={db_user};"
    f"PWD={db_password}"
)
engine = create_engine(f"mssql+pyodbc:///?odbc_connect={params_db}", fast_executemany=True)

schema_sql = """
DROP TABLE IF EXISTS FilmeGenuri;
DROP TABLE IF EXISTS Recenzii;
DROP TABLE IF EXISTS Filme;
DROP TABLE IF EXISTS Colectii;
DROP TABLE IF EXISTS Genuri;
DROP TABLE IF EXISTS Utilizatori;

CREATE TABLE Genuri (
    id INT PRIMARY KEY,
    nume NVARCHAR(100) NOT NULL
);

CREATE TABLE Colectii (
    id INT PRIMARY KEY,
    nume NVARCHAR(255) NOT NULL,
    cale_poster NVARCHAR(255)
);

CREATE TABLE Utilizatori (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nume_utilizator NVARCHAR(255) NOT NULL UNIQUE,
    email NVARCHAR(255),
    parola_criptata NVARCHAR(255),
    rol NVARCHAR(50) NOT NULL DEFAULT 'UTILIZATOR' CHECK (rol IN ('UTILIZATOR', 'MODERATOR', 'ADMINISTRATOR')),
    este_import_tmdb BIT DEFAULT 1
);

CREATE TABLE Filme (
    id INT PRIMARY KEY,
    titlu NVARCHAR(255) NOT NULL,
    data_lansare DATE,
    descriere NVARCHAR(MAX),
    medie_note FLOAT CHECK (medie_note >= 0 AND medie_note <= 10),
    numar_note INT CHECK (numar_note >= 0),
    id_colectie INT,
    FOREIGN KEY (id_colectie) REFERENCES Colectii(id)
);

CREATE TABLE Recenzii (
    id INT IDENTITY(1,1) PRIMARY KEY,
    id_film INT NOT NULL,
    id_utilizator INT NOT NULL,
    numar_stele INT NOT NULL CHECK (numar_stele >= 1 AND numar_stele <= 5),
    continut NVARCHAR(MAX) NOT NULL,
    status NVARCHAR(30) NOT NULL DEFAULT 'APROBAT' CHECK (status IN ('APROBAT', 'IN_ASTEPTARE', 'RESPINS')),
    data_creare DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (id_film) REFERENCES Filme(id),
    FOREIGN KEY (id_utilizator) REFERENCES Utilizatori(id)
);

CREATE TABLE FilmeGenuri (
    id_film INT,
    id_gen INT,
    PRIMARY KEY (id_film, id_gen),
    FOREIGN KEY (id_film) REFERENCES Filme(id),
    FOREIGN KEY (id_gen) REFERENCES Genuri(id)
);
"""

try:
    with engine.begin() as conn:
        conn.execute(text(schema_sql))
    print("Structura creata cu succes!")

    print("Incarcare date...")
    df_genuri.to_sql('Genuri', con=engine, if_exists='append', index=False)
    df_colectii.to_sql('Colectii', con=engine, if_exists='append', index=False)
    
    # Inseram cu IDENTITY_INSERT ON pentru tabelele cu autoincrement
    with engine.begin() as conn:
        conn.execute(text("SET IDENTITY_INSERT Utilizatori ON;"))
        df_utilizatori.to_sql('Utilizatori', con=conn, if_exists='append', index=False)
        conn.execute(text("SET IDENTITY_INSERT Utilizatori OFF;"))

    df_filme.to_sql('Filme', con=engine, if_exists='append', index=False)

    if not df_recenzii.empty:
        with engine.begin() as conn:
            conn.execute(text("SET IDENTITY_INSERT Recenzii ON;"))
            df_recenzii.to_sql('Recenzii', con=conn, if_exists='append', index=False)
            conn.execute(text("SET IDENTITY_INSERT Recenzii OFF;"))

    if not df_filme_genuri.empty:
        df_filme_genuri.to_sql('FilmeGenuri', con=engine, if_exists='append', index=False)
    
    print("\nSUCCES! Baza de date a fost populata in Azure.")
    print("Conturi de test create (parola: Parola123!):")
    print(" - admin (ADMINISTRATOR)")
    print(" - moderator (MODERATOR)")
    print(" - utilizator (UTILIZATOR)")
except Exception as e:
    print(f"Eroare: {e}")