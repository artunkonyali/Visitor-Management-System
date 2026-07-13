<script>
    import { onMount } from 'svelte';
    import { slide } from 'svelte/transition';
    import { get } from 'svelte/store';
    import { auth } from '../lib/auth.js';

    let users = [];
    let isLoading = true;
    let errorMessage = '';
    let searchQuery = '';

    // Form State
    let showAddForm = false;
    let newFullName = '';
    let newUsername = '';
    let newPassword = '';
    let newRole = 'RECEPT'; // Default role

    onMount(() => {
        fetchUsers();
    });

    // --- API CALLS (SECURED WITH JWT TOKEN) ---

    async function fetchUsers() {
        const token = get(auth).token;
        try {
            const res = await fetch('/api/users', {
                headers: { 'Authorization': `Bearer ${token}` } // SHOWING THE BADGE
            });
            if (res.ok) {
                users = await res.json();
            } else {
                errorMessage = 'Kullanıcı listesi alınamadı. Yetkiniz olmayabilir.';
            }
        } catch (error) {
            errorMessage = 'Sunucu bağlantı hatası.';
        } finally {
            isLoading = false;
        }
    }

    async function handleAddUser(event) {
        event.preventDefault();
        const token = get(auth).token;

        try {
            const res = await fetch('/api/users', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}` // SHOWING THE BADGE
                },
                body: JSON.stringify({
                    fullName: newFullName,
                    username: newUsername,
                    password: newPassword,
                    role: newRole
                })
            });

            if (res.ok) {
                const addedUser = await res.json();
                users = [...users, addedUser]; // Reactively update table

                // Reset form
                newFullName = '';
                newUsername = '';
                newPassword = '';
                newRole = 'RECEPT';
                showAddForm = false;
            } else {
                errorMessage = 'Kullanıcı eklenirken hata oluştu.';
            }
        } catch (error) {
            errorMessage = 'Bağlantı hatası.';
        }
    }

    async function deleteUser(id, targetUsername) {
        errorMessage = '';

        if (!confirm('Bu kullanıcıyı silmek istediğinize emin misiniz?')) return;

        const myUsername = get(auth).username;

        // 1. Kendi Kendini Silme Koruması (Büyük/Küçük Harf Korumalı)
        if (myUsername && targetUsername && myUsername.toLowerCase() === targetUsername.toLowerCase()) {
            errorMessage = `'${myUsername}' hesabı ile giriş yaptınız. Kendi aktif hesabınızı silemezsiniz!`;
            return; // İşlemi anında durdur!
        }

        const token = get(auth).token;
        try {
            const res = await fetch(`/api/users/${id}`, {
                method: 'DELETE',
                headers: { 'Authorization': `Bearer ${token}` } // SHOWING THE BADGE
            });

            if (res.ok) {
                users = users.filter(u => u.id !== id);
            } else {
                errorMessage = 'Silme işlemi başarısız oldu.';
            }
        } catch (error) {
            errorMessage = 'Bağlantı hatası.';
        }
    }

    // --- REACTIVITY ---
    $: filteredUsers = users.filter(u => {
        const search = searchQuery.toLowerCase();
        const fName = (u.fullName || '').toLowerCase();
        const uName = (u.username || '').toLowerCase();
        return fName.includes(search) || uName.includes(search);
    });
</script>

<div class="p-8">
    <div class="bg-white p-6 rounded-lg shadow-md mb-8">

        <!-- HEADER -->
        <div class="flex justify-between items-center border-b pb-4 mb-6">
            <h2 class="text-xl font-bold text-slate-800">SİSTEM KULLANICILARI</h2>
            <button
                    on:click={() => showAddForm = !showAddForm}
                    class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded text-sm transition-colors">
                {showAddForm ? '[-] İptal' : '[+] YENİ KULLANICI'}
            </button>
        </div>

        <!-- ERROR ALERTS -->
        {#if errorMessage}
            <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-r">
                <p class="text-red-700 text-sm font-medium">{errorMessage}</p>
            </div>
        {/if}

        <!-- ADD USER FORM -->
        {#if showAddForm}
            <div transition:slide|local class="bg-slate-50 p-5 rounded-lg mb-6 border border-slate-200">
                <form on:submit={handleAddUser} class="grid grid-cols-1 md:grid-cols-5 gap-4 items-end">
                    <div class="md:col-span-1">
                        <label class="block text-xs font-bold text-slate-600 mb-1">Ad Soyad</label>
                        <input type="text" bind:value={newFullName} required class="w-full border rounded p-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none">
                    </div>
                    <div class="md:col-span-1">
                        <label class="block text-xs font-bold text-slate-600 mb-1">Kullanıcı Adı</label>
                        <input type="text" bind:value={newUsername} required class="w-full border rounded p-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none">
                    </div>
                    <div class="md:col-span-1">
                        <label class="block text-xs font-bold text-slate-600 mb-1">Şifre</label>
                        <input type="password" bind:value={newPassword} required class="w-full border rounded p-2 text-sm focus:ring-2 focus:ring-blue-500 outline-none">
                    </div>
                    <div class="md:col-span-1">
                        <label class="block text-xs font-bold text-slate-600 mb-1">Rol</label>
                        <select bind:value={newRole} class="w-full border rounded p-2 text-sm bg-white focus:ring-2 focus:ring-blue-500 outline-none">
                            <option value="RECEPT">RECEPT (Resepsiyon)</option>
                            <option value="ADMIN">ADMIN (Yönetici)</option>
                        </select>
                    </div>
                    <div class="md:col-span-1">
                        <button type="submit" class="w-full bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-4 rounded text-sm transition-colors">
                            Kaydet
                        </button>
                    </div>
                </form>
            </div>
        {/if}

        <!-- SEARCH BAR -->
        <div class="mb-4 w-full md:w-1/3">
            <input
                    type="text"
                    bind:value={searchQuery}
                    placeholder="[ Arama Yap... ]"
                    class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500"
            />
        </div>

        <!-- DATA TABLE -->
        {#if isLoading}
            <div class="text-center py-4 text-slate-500 text-sm">Yükleniyor...</div>
        {:else}
            <div class="overflow-x-auto border rounded-t-lg">
                <table class="w-full text-left border-collapse">
                    <thead>
                    <tr class="bg-slate-100 text-sm text-slate-600 border-b">
                        <th class="p-3 font-semibold">Ad Soyad</th>
                        <th class="p-3 font-semibold">Kullanıcı Adı</th>
                        <th class="p-3 font-semibold">Rol</th>
                        <th class="p-3 font-semibold text-center w-24">İşlem</th>
                    </tr>
                    </thead>
                    <tbody>
                    {#each filteredUsers as user (user.id || user.username)}
                        <tr class="text-sm border-b hover:bg-slate-50" transition:slide|local>
                            <td class="p-3 font-medium text-slate-800">{user.fullName || '-'}</td>
                            <td class="p-3 text-slate-600">{user.username}</td>
                            <td class="p-3">
                  <span class={`px-2 py-1 text-xs font-bold rounded ${user.role === 'ADMIN' ? 'bg-purple-100 text-purple-700' : 'bg-slate-200 text-slate-700'}`}>
                    {user.role}
                  </span>
                            </td>
                            <td class="p-3 text-center">
                                <button on:click={() => deleteUser(user.id, user.username)} class="text-red-600 hover:text-red-800 hover:bg-red-50 px-2 py-1 rounded text-xs font-bold transition-colors">
                                    [Sil]
                                </button>
                            </td>
                        </tr>
                    {:else}
                        <tr>
                            <td colspan="4" class="p-4 text-center text-slate-500 text-sm">Kullanıcı bulunamadı.</td>
                        </tr>
                    {/each}
                    </tbody>
                </table>
            </div>
        {/if}

    </div>
</div>