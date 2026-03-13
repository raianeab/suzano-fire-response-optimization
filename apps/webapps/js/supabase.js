const supabaseUrl = "https://wkugmypjrwsujjohtaay.supabase.co";

const supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6IndrdWdteXBqcndzdWpqb2h0YWF5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzMwODM1ODYsImV4cCI6MjA4ODY1OTU4Nn0.EJpWwJeIUCLriQxSqJgtKDqGcu5SU450VSdArH91-r0";

window.supabaseClient = window.supabase.createClient(
  supabaseUrl,
  supabaseKey
);