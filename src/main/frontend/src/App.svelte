<script>
  import { currentPath, navigate } from "./store.js";
  import {auth, logoutUser} from "./lib/auth.js";

  import Login from "./pages/Login.svelte";
  import Dashboard from "./pages/Dashboard.svelte";
  import Personnel from "./pages/Personnel.svelte";
  import Reports from "./pages/Reports.svelte";
  import Users from "./pages/Users.svelte";

  //access control
  $: if (!$auth.isAuthenticated && $currentPath !== '/login') {
    navigate('/login');
  }
</script>

{#if !$auth.isAuthenticated}
  <Login />
{:else}
  <div class="flex min-h-screen bg-slate-100">

    <!-- SIDEBAR -->
    <aside class="w-64 bg-slate-800 text-white min-h-screen flex flex-col">
      <div class="p-6 font-bold text-xl border-b border-slate-700">VMS Panel</div>
      <nav class="flex-1 p-4 space-y-2 flex flex-col">
        <!-- We use buttons with our navigate function to change the URL smoothly -->
        <button on:click={() => navigate('/')} class="text-left px-4 py-2 rounded hover:bg-slate-700 {$currentPath === '/' ? 'bg-blue-600' : ''}">> Dashboard</button>
        <button on:click={() => navigate('/personnel')} class="text-left px-4 py-2 rounded hover:bg-slate-700 {$currentPath === '/personnel' ? 'bg-blue-600' : ''}">> Personel</button>
        <button on:click={() => navigate('/reports')} class="text-left px-4 py-2 rounded hover:bg-slate-700 {$currentPath === '/reports' ? 'bg-blue-600' : ''}">> Raporlar</button>
        {#if $auth.role === 'ADMIN'}
          <button on:click={() => navigate('/users')} class="text-left px-4 py-2 rounded hover:bg-slate-700 {$currentPath === '/users' ? 'bg-blue-600' : ''}">> Kullanıcılar</button>
        {/if}
      </nav>
    </aside>

    <!-- MAIN CONTENT AREA -->
    <main class="flex-1 flex flex-col">
      <header class="bg-white shadow-sm p-4 flex justify-between items-center">
        <div class="font-semibold text-slate-700">HOŞGELDİN, {$auth.username?$auth.username.toUpperCase() : ''}!</div>
        <button on:click={() => { logoutUser(); navigate('/login'); }} class="bg-slate-200 hover:bg-slate-300 text-slate-700 py-1 px-3 rounded">
          Çıkış Yap
        </button>
      </header>

      <!-- URL ENDPOINTS RENDERER -->
      <div class="flex-1">
        {#if $currentPath === '/'}
          <Dashboard />
        {:else if $currentPath === '/personnel'}
          <Personnel />
        {:else if $currentPath === '/reports'}
          <Reports />
        {:else if $currentPath === '/users'}
          <Users />
        {:else if $currentPath !== '/login'}
          <div class="p-8 text-2xl font-bold text-slate-600">404 - Sayfa Bulunamadı</div>
        {/if}
      </div>
    </main>

  </div>
{/if}