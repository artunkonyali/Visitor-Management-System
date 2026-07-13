<script>
  import { onMount } from 'svelte';
  import { slide } from 'svelte/transition';
  import { get } from 'svelte/store';
  import { auth } from '../lib/auth.js';

  let personnelList = [];
  let isLoading = true;
  let errorMessage = "";

  onMount(async ()=> {
    try {
      const token = get(auth).token;
      const res =await fetch('/api/personnel', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      if(res.ok){
        personnelList = await res.json();
      }else{
        errorMessage = "Veriler Alındamadı.";
      }
    }catch (error){
      errorMessage = "Sunucuya bağlantı hatası";
      console.error("Fetch error: ",error);
    } finally{
      isLoading = false;
    }
  })


  let searchQuery = '';
  let showAddForm = false;

  // form state
  let newName = '';
  let newDept = '';
  let newTitle = '';
  let newEmail = '';

  // SVELTE REACTIVITY: This line automatically re-filters the list whenever the user types in the search bar!
  $: filteredPersonnel = personnelList.filter(p =>
          (p.fullName || '').toLowerCase().includes((searchQuery || '').toLowerCase())
  );

  async function addPersonnel() {
    errorMessage = '';
    if (newName && newDept && newTitle && newEmail) {
      const newPerson = {
        fullName: newName,
        department: newDept,
        title: newTitle,
        email: newEmail
      };

      const token = get(auth).token;
      const res = await fetch('/api/personnel', {
        method: 'POST',
        headers: {'Content-Type': 'application/json',
          "Authorization": `Bearer ${token}`},
        body: JSON.stringify(newPerson)
      });

      if (res.ok) {
        const savedPerson = await res.json(); // Backend should return the item with its new DB ID
        personnelList = [...personnelList, savedPerson];

        newName = '';
        newDept = '';
        newTitle = '';
        newEmail = '';
        showAddForm = false;
      } else {
        const errorText = await res.text();
        console.error("Backend Error:", res.status, errorText);
        errorMessage = `Personel Ekleme Hatası (${res.status}): ${errorText}`;
      }
    }
  }

  async function deletePersonnel(id) {
    errorMessage = '';
    const token = get(auth).token;
    const res = await fetch(`/api/personnel/${id}`, {
      method: 'DELETE',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    if (res.ok) {
      //remove from screen
      personnelList = personnelList.filter(p => p.id !== id);
    } else {
      const errorText = await res.text();
      console.error("Backend Error:", res.status, errorText);
      errorMessage = `Personel Silme Hatası (${res.status}): ${errorText}`;
    }
  }
</script>

<div class="p-8">
  <div class="bg-white p-6 rounded-lg shadow-md">

    <!-- HEADER ROW -->
    <div class="flex justify-between items-center border-b pb-4 mb-4">
      <h2 class="text-xl font-bold text-slate-800">PERSONEL YÖNETİMİ</h2>
      <button
        on:click={() => showAddForm = !showAddForm}
        class="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded transition-colors"
      >
        {showAddForm ? '[-] Kapat' : '[+] YENİ PERSONEL'}
      </button>
    </div>

    {#if errorMessage}
      <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-r shadow-sm">
        <p class="text-red-700 font-medium">{errorMessage}</p>
      </div>
    {/if}

    <!-- YENİ PERSONEL FORMU (Toggles visibility) -->
    {#if showAddForm}
      <div transition:slide|local class="bg-slate-50 p-4 rounded mb-6 border border-slate-200">
        <form on:submit|preventDefault={addPersonnel} class="flex gap-4 items-end">
          <div class="flex-1">
            <label class="block text-sm font-medium text-slate-700 mb-1">İsim Soyisim</label>
            <input type="text" bind:value={newName} class="w-full border border-slate-300 rounded px-3 py-2" required />
          </div>
          <div class="flex-1">
            <label class="block text-sm font-medium text-slate-700 mb-1">Departman</label>
            <input type="text" bind:value={newDept} class="w-full border border-slate-300 rounded px-3 py-2" required />
          </div>
          <div class="flex-1">
            <label class="block text-sm font-medium text-slate-700 mb-1">Ünvan</label>
            <input type="text" bind:value={newTitle} class="w-full border border-slate-300 rounded px-3 py-2" required />
          </div>
          <div class="flex-1">
            <label class="block text-sm font-medium text-slate-700 mb-1">Email</label>
            <input type="email" bind:value={newEmail} class="w-full border border-slate-300 rounded px-3 py-2" required />
          </div>
          <button type="submit" class="bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-6 rounded h-10">
            KAYDET
          </button>
        </form>
      </div>
    {/if}

    <!-- SEARCH BAR -->
    <div class="mb-4">
      <input
        type="text"
        bind:value={searchQuery}
        placeholder="Arama Yap..."
        class="w-full md:w-1/3 border border-slate-300 rounded px-3 py-2 focus:outline-none focus:border-blue-500"
      />
    </div>

    <!-- PERSONNEL TABLE -->
    <div class="overflow-x-auto">
      <table class="w-full text-left border-collapse">
        <thead>
          <tr class="bg-slate-100 text-sm text-slate-600">
            <th class="p-3 border-b">İsim Soyisim</th>
            <th class="p-3 border-b">Departman</th>
            <th class="p-3 border-b">Ünvan</th>
            <th class="p-3 border-b">Email</th>
            <th class="p-3 border-b w-24 text-center">İşlem</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredPersonnel as person (person.id)}
            <tr class="text-sm border-b hover:bg-slate-50" transition:slide|local >
              <td class="p-3">{person.fullName}</td>
              <td class="p-3">{person.department}</td>
              <td class="p-3">{person.title}</td>
              <td>{person.email}</td>
              <td class="p-3 text-center">
                <button
                  on:click={() => deletePersonnel(person.id)}
                  class="bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded text-xs font-bold transition-colors"
                >
                  Sil
                </button>
              </td>
            </tr>
          {:else}
            <tr>
              <td colspan="4" class="p-4 text-center text-slate-500">Personel bulunamadı.</td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>

  </div>
</div>