// ─────────────────────────────────────────────────────────────────────────────
// supabase.js — Configuração central do banco de dados Supabase
// Todas as páginas do projeto usam window.supabaseClient para operações de BD
// ─────────────────────────────────────────────────────────────────────────────

const SUPABASE_URL = "https://nnrqsxcbbfdfynfgoxxy.supabase.co";
const SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5ucnFzeGNiYmZkZnluZmdveHh5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzM4NjUxMjksImV4cCI6MjA4OTQ0MTEyOX0.-KoZ-Qdgz-agxmhKcCqAXrTPSoA71s3q81ocY5qnRHk";

window.supabaseClient = window.supabase.createClient(SUPABASE_URL, SUPABASE_ANON_KEY);
