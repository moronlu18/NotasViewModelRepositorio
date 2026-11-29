// API REST de notas para el ejercicio NotasViewModelRepositorio de DEINT.
// Las notas se guardan en memoria (igual que InMemoryRepository en la app):
// si Render reinicia o duerme el servidor, vuelven las notas de ejemplo.
//
//   GET    /notes        -> todas las notas
//   GET    /notes/:id    -> una nota (404 si no existe)
//   POST   /notes        -> crea una nota   { "id": 7 (opcional), "title": "...", "content": "..." }
//   PUT    /notes/:id    -> modifica una nota
//   DELETE /notes/:id    -> borra una nota

const express = require("express");

const app = express();
app.use(express.json()); // para leer el JSON que llega en el cuerpo de las peticiones

// "Base de datos" en memoria
let notes = [
  { id: 1, title: "Bienvenida", content: "Esta nota viene de la API en Render" },
  { id: 2, title: "Compra", content: "Leche, pan y huevos" },
  { id: 3, title: "DEINT", content: "Repasar MVVM, Navigation y Retrofit" },
];
let nextId = 4;

// Página de inicio: sirve para comprobar que el servicio está vivo
app.get("/", (req, res) => {
  res.json({ status: "ok", endpoints: ["/notes", "/notes/:id"] });
});

app.get("/notes", (req, res) => {
  res.json(notes);
});

app.get("/notes/:id", (req, res) => {
  const note = notes.find((n) => n.id === Number(req.params.id));
  if (!note) return res.status(404).json({ error: "Nota no encontrada" });
  res.json(note);
});

// Crea una nota. El "id" es opcional:
//  - si llega, se respeta (debe ser un entero > 0 y no puede estar repetido -> 409),
//  - si no llega, el servidor asigna el siguiente libre.
// Tampoco se permiten dos notas con el mismo título (sin distinguir mayúsculas -> 409).
app.post("/notes", (req, res) => {
  const { id, title, content } = req.body ?? {};
  if (!title || typeof title !== "string") {
    return res.status(400).json({ error: "El título es obligatorio" });
  }

  let newId;
  if (id === undefined || id === null) {
    newId = nextId;
  } else {
    if (!Number.isInteger(id) || id <= 0) {
      return res.status(400).json({ error: "El id debe ser un entero mayor que 0" });
    }
    if (notes.some((n) => n.id === id)) {
      return res.status(409).json({ error: "Ya existe una nota con ese id" });
    }
    newId = id;
  }

  const sameTitle = notes.some(
    (n) => n.title.trim().toLowerCase() === title.trim().toLowerCase()
  );
  if (sameTitle) {
    return res.status(409).json({ error: "Ya existe una nota con ese título" });
  }

  const note = { id: newId, title, content: content ?? "" };
  notes.push(note);
  // El siguiente id automático siempre será mayor que el mayor existente
  nextId = Math.max(nextId, newId + 1);
  res.status(201).json(note);
});

app.put("/notes/:id", (req, res) => {
  const id = Number(req.params.id);
  const index = notes.findIndex((n) => n.id === id);
  if (index === -1) return res.status(404).json({ error: "Nota no encontrada" });
  const { title, content } = req.body ?? {};
  if (!title || typeof title !== "string") {
    return res.status(400).json({ error: "El título es obligatorio" });
  }
  notes[index] = { id, title, content: content ?? "" };
  res.json(notes[index]);
});

app.delete("/notes/:id", (req, res) => {
  const id = Number(req.params.id);
  const before = notes.length;
  notes = notes.filter((n) => n.id !== id);
  if (notes.length === before) return res.status(404).json({ error: "Nota no encontrada" });
  res.status(204).end();
});

// Render indica el puerto en la variable de entorno PORT
const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`API de notas escuchando en el puerto ${PORT}`));
