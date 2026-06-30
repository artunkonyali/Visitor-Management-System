<script>
  // dummy data
  let personnelList = [
    { id: 1, fullName: 'Ahmet Demir', department: 'Yazılım', title: 'Uzman' },
    { id: 2, fullName: 'Mehmet Can', department: 'İK', title: 'Direktör' },
    { id: 3, fullName: 'Selin Ak', department: 'Pazarlama', title: 'Uzman' }
  ];

  let searchQuery = '';
  let showAddForm = false;

  // form state
  let newName = '';
  let newDept = '';
  let newTitle = '';

  // SVELTE REACTIVITY: This line automatically re-filters the list whenever the user types in the search bar!
  $: filteredPersonnel = personnelList.filter(p =>
    p.fullName.toLowerCase().includes(searchQuery.toLowerCase())
  );

  function addPersonnel() {
    if (newName && newDept && newTitle) {
      // Reassigning the array triggers Svelte's reactivity to update the UI instantly
      personnelList = [...personnelList, {
        id: Date.now(),
        fullName: newName,
        department: newDept,
        title: newTitle
      }];

      // Reset form
      newName = '';
      newDept = '';
      newTitle = '';
      showAddForm = false;
    }
  }

  function deletePersonnel(id) {
    // filtering out deleted id ui trigger
    personnelList = personnelList.filter(p => p.id !== id);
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

    <!-- YENİ PERSONEL FORMU (Toggles visibility) -->
    {#if showAddForm}
      <div class="bg-slate-50 p-4 rounded mb-6 border border-slate-200">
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
            <th class="p-3 border-b w-24 text-center">İşlem</th>
          </tr>
        </thead>
        <tbody>
          {#each filteredPersonnel as person (person.id)}
            <tr class="text-sm border-b hover:bg-slate-50">
              <td class="p-3">{person.fullName}</td>
              <td class="p-3">{person.department}</td>
              <td class="p-3">{person.title}</td>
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