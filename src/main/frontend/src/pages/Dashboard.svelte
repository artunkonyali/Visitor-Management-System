<script>
  import { onMount, onDestroy } from 'svelte';

  let newVisitorName = '';
  let selectedHost = '';
  let dummyPersonnel = ['Ahmet Bey', 'İK Müdürü', 'Mehmet Can', 'Selin Ak'];

  let visitors = [
    { id: 1, name: 'Ali Yılmaz', host: 'Ahmet Bey', entryTime: new Date(Date.now() - 15 * 60000) },
    { id: 2, name: 'Ayşe Nur', host: 'İK Müdürü', entryTime: new Date(Date.now() - 5 * 60000) }
  ];

  let currentTime = new Date();
  let timer;

  onMount(() => {
    timer = setInterval(() => {
      currentTime = new Date();
    }, 1000);
  });

  onDestroy(() => {
    clearInterval(timer);
  });

  function formatDuration(entryTime) {
    const diffMs = currentTime - entryTime;
    const diffMins = Math.floor(diffMs / 60000);
    const diffSecs = Math.floor((diffMs % 60000) / 1000);
    return `${String(diffMins).padStart(2, '0')}:${String(diffSecs).padStart(2, '0')}`;
  }

  function addVisitor() {
    if (newVisitorName && selectedHost) {
      visitors = [...visitors, {
        id: Date.now(),
        name: newVisitorName,
        host: selectedHost,
        entryTime: new Date()
      }];
      newVisitorName = '';
      selectedHost = '';
    }
  }

  function checkoutVisitor(id) {
    visitors = visitors.filter(v => v.id !== id);
  }
</script>

<div class="p-8">
  <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">

    <!-- LEFT: YENİ ZİYARETÇİ KAYDI -->
    <div class="bg-white p-6 rounded-lg shadow-md h-fit">
      <h3 class="text-lg font-bold text-slate-800 mb-4 border-b pb-2">[+] YENİ ZİYARETÇİ KAYDI</h3>
      <form on:submit|preventDefault={addVisitor} class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">İsim Soyisim</label>
          <input type="text" bind:value={newVisitorName} class="w-full border border-slate-300 rounded px-3 py-2" placeholder="Ziyaretçi Adı" required />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Kimi Görecek</label>
          <select bind:value={selectedHost} class="w-full border border-slate-300 rounded px-3 py-2 bg-white" required>
            <option value="" disabled selected>Seçiniz v</option>
            {#each dummyPersonnel as person}
              <option value={person}>{person}</option>
            {/each}
          </select>
        </div>
        <button type="submit" class="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded mt-2">
          EKLE
        </button>
      </form>
    </div>

    <!-- RIGHT: CANLI TAKİP -->
    <div class="bg-white p-6 rounded-lg shadow-md">
      <h3 class="text-lg font-bold text-slate-800 mb-4 border-b pb-2">BİNADAKİ GÜNCEL ZİYARETÇİLER (CANLI)</h3>
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="bg-slate-100 text-sm text-slate-600">
              <th class="p-3 border-b">Ziyaretçi</th>
              <th class="p-3 border-b">Kimi Görecek</th>
              <th class="p-3 border-b">Süre</th>
              <th class="p-3 border-b">İşlem</th>
            </tr>
          </thead>
          <tbody>
            {#each visitors as visitor (visitor.id)}
              <tr class="text-sm border-b hover:bg-slate-50">
                <td class="p-3">{visitor.name}</td>
                <td class="p-3">{visitor.host}</td>
                <td class="p-3 font-mono">{formatDuration(visitor.entryTime)}</td>
                <td class="p-3">
                  <button on:click={() => checkoutVisitor(visitor.id)} class="bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded text-xs font-bold transition-colors">
                    ÇIKIŞ
                  </button>
                </td>
              </tr>
            {:else}
              <tr>
                <td colspan="4" class="p-4 text-center text-slate-500">İçeride ziyaretçi bulunmamaktadır.</td>
              </tr>
            {/each}
          </tbody>
        </table>
      </div>
    </div>

  </div>
</div>