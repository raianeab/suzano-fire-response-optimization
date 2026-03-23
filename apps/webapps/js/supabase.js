const supabaseUrl = "https://nnrqsxcbbfdfynfgoxxy.supabase.co";

const supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im5ucnFzeGNiYmZkZnluZmdveHh5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzM4NjUxMjksImV4cCI6MjA4OTQ0MTEyOX0.-KoZ-Qdgz-agxmhKcCqAXrTPSoA71s3q81ocY5qnRHk";
window.supabaseClient = window.supabase.createClient(
  supabaseUrl,
  supabaseKey
);