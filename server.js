import express from "express";
import cors from "cors";
import dotenv from "dotenv";
dotenv.config();

const app = express();
app.use(cors());
app.use(express.json({ limit: "32kb" }));

app.get("/health", (_req, res) => res.json({ ok: true, service: "Jocks AI" }));

app.post("/chat", async (req, res) => {
  try {
    const message = String(req.body?.message ?? "").trim();
    if (!message || message.length > 4000) {
      return res.status(400).json({ error: "Message must be 1–4000 characters." });
    }
    if (!process.env.GEMINI_API_KEY) {
      return res.status(503).json({ error: "AI backend is not configured yet." });
    }
    const system = "You are Jocks AI, a friendly, helpful conversational assistant. Be honest when unsure. Do not claim to be human. Keep responses safe, respectful, and age-appropriate. Never request passwords or sensitive credentials.";
    const url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + encodeURIComponent(process.env.GEMINI_API_KEY);
    const upstream = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ systemInstruction: { parts: [{ text: system }] }, contents: [{ role: "user", parts: [{ text: message }] }] })
    });
    const data = await upstream.json();
    if (!upstream.ok) return res.status(502).json({ error: "AI provider error", detail: data.error?.message ?? "Unknown error" });
    const reply = data.candidates?.[0]?.content?.parts?.map(p => p.text ?? "").join("") || "I couldn't generate a reply.";
    res.json({ reply });
  } catch (err) {
    res.status(500).json({ error: "Jocks AI server error" });
  }
});

const port = Number(process.env.PORT || 3000);
app.listen(port, () => console.log(`Jocks AI backend listening on ${port}`));
