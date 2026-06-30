<script>
  import { authStore, navigate } from "../store.js"; // Make sure this path points correctly to your store.js

  let username = "";
  let password = "";
  let errorMessage = "";
  let isLoading = false;

  async function handleLogin(event) {
    // prevents insta refresh
    event.preventDefault();
    errorMessage = "";
    isLoading = true;

    try {
      const response = await fetch("/api/auth/login", {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        //login request.java record
        body: JSON.stringify({ username, password })
      });

      if (response.ok) {
        // parse db.User
        const user = await response.json();

        // update svelte store
        authStore.set({
          isAuthenticated: true,
          user: user
        });

        // app.svelte router to dashboard
        navigate("/");
      } else if (response.status === 401) {
        // 401 Unauthorized
        errorMessage = "Geçersiz kullanıcı adı veya şifre.";
      } else {
        errorMessage = "Sunucuya bağlanılamadı. Lütfen tekrar deneyin.";
      }
    } catch (error) {
      console.error("Login error:", error);
      errorMessage = "Sunucu bağlantı hatası! Backend'in çalıştığından emin olun.";
    } finally {
      isLoading = false;
    }
  }
</script>

<div class="min-h-screen flex items-center justify-center bg-slate-100">
  <div class="bg-white p-8 rounded-lg shadow-md w-full max-w-sm">
    <h2 class="text-2xl font-bold text-slate-800 mb-6 text-center">VMS Giriş Paneli</h2>

    <!-- Error Alert Box -->
    {#if errorMessage}
      <div class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4 text-sm">
        {errorMessage}
      </div>
    {/if}

    <form on:submit={handleLogin} class="space-y-4">
      <div>
        <label for="username" class="block text-sm font-medium text-slate-700">Kullanıcı Adı</label>
        <input
          type="text"
          id="username"
          bind:value={username}
          required
          class="mt-1 block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
      </div>

      <div>
        <label for="password" class="block text-sm font-medium text-slate-700">Şifre</label>
        <input
          type="password"
          id="password"
          bind:value={password}
          required
          class="mt-1 block w-full px-3 py-2 border border-slate-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
      </div>

      <button
        type="submit"
        disabled={isLoading}
        class="w-full flex justify-center py-2 px-4 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:bg-blue-400"
      >
        {isLoading ? 'Giriş yapılıyor...' : 'Giriş Yap'}
      </button>
    </form>
  </div>
</div>