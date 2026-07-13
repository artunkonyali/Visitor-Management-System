<script>
  import { onMount, onDestroy } from 'svelte';
  import { slide } from 'svelte/transition';
  import { get } from 'svelte/store';
  import { auth } from '../lib/auth.js';

  // --- 1. STATE VARIABLES ---
  let visitorList = [];
  let personnelList = []; // Used to populate the HTML dropdown
  let errorMessage = '';

  // Form state
  let newFullName = '';
  let selectedHostId = '';

  // Timer state
  let currentTime = new Date();
  let timer;

  // --- 2. LIFECYCLE (Page Load & Unload) ---
  onMount(async () => {
    // Start the live clock for the 'Geçen Süre' calculation
    timer = setInterval(() => {
      currentTime = new Date();
    }, 1000);


    // Fetch active visitors and personnel list simultaneously
    try {
      const token = get(auth).token;
      const [visitorRes, personnelRes] = await Promise.all([
        fetch('/api/visitors/active', {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }),
        fetch('/api/personnel', {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        })
      ]);

      if (visitorRes.ok && personnelRes.ok) {
        visitorList = await visitorRes.json();
        personnelList = await personnelRes.json();
      } else {
        errorMessage = 'Veriler yüklenirken hata oluştu.';
      }
    } catch (error) {
      errorMessage = 'Sunucu bağlantı hatası.';
      console.error("Fetch error: ", error);
    }
  });

  onDestroy(() => {
    // Clean up the timer when the user navigates to a different page
    clearInterval(timer);
  });

  // --- 3. HELPER FUNCTIONS ---
  // Calculates how long the visitor has been inside
  function formatDuration(timeString) {
    if (!timeString) return "00:00:00";

    const entryTimeMs = new Date(timeString).getTime();
    const nowMs = currentTime.getTime();
    const diffMs = nowMs - entryTimeMs;

    // Safety check if server time is slightly ahead of local computer time
    if (diffMs < 0) return "00:00:00";

    const diffHrs = Math.floor(diffMs / 3600000);
    const diffMins = Math.floor((diffMs % 3600000) / 60000);
    const diffSecs = Math.floor((diffMs % 60000) / 1000);

    return `${String(diffHrs).padStart(2, '0')}:${String(diffMins).padStart(2, '0')}:${String(diffSecs).padStart(2, '0')}`;
  }

  // Formats raw database timestamps into clean local time (e.g., 14:30)
  function formatTime(timeString) {
    if (!timeString) return '-';
    return new Date(timeString).toLocaleTimeString('tr-TR', {
      hour: '2-digit', minute: '2-digit'
    });
  }

  // --- 4. ACTION FUNCTIONS ---
  async function checkInVisitor() {
    errorMessage = ''; // Clear previous errors

    if (newFullName && selectedHostId) {
      const payload = { fullName: newFullName, hostId: selectedHostId };

      try {
        const token = get(auth).token;
        const res = await fetch('/api/visitors', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json',
            "Authorization": `Bearer ${token}`},
          body: JSON.stringify(payload)
        });

        if (res.ok) {
          const savedVisitor = await res.json();
          // Add to the top of the array so it appears instantly on the dashboard
          visitorList = [savedVisitor, ...visitorList];

          // Clear the form
          newFullName = '';
          selectedHostId = '';
        } else {
          const errorText = await res.text();
          errorMessage = `Giriş Hatası (${res.status}): ${errorText}`;
        }
      } catch (error) {
        errorMessage = 'Sunucuya ulaşılamadı.';
      }
    }
  }

  async function checkOutVisitor(id) {
    errorMessage = ''; // Clear previous errors

    try {
      const token = get(auth).token;
      const res = await fetch(`/api/visitors/${id}/checkout`, {
        method: 'PUT',
        headers: {
          'Authorization': `Bearer ${token}`}
      });

      if (res.ok) {
        visitorList = visitorList.filter(v => v.id !== id);
      } else {
        const errorText = await res.text();
        errorMessage = `Çıkış Hatası (${res.status}): ${errorText}`;
      }
    } catch (error) {
      errorMessage = 'Sunucuya ulaşılamadı.';
    }
  }
</script>

<div class="p-8">

  <div class="flex justify-between items-center mb-8 bg-white p-5 rounded-lg shadow-md border-l-4 border-blue-600">
    <div>
      <h2 class="text-2xl font-extrabold text-slate-800 tracking-tight">KONTROL PANELİ</h2>
      <p class="text-sm text-slate-500 font-medium mt-1">Ziyaretçi Yönetim Sistemi</p>
    </div>

    <div class="text-green-400 px-6 py-3 rounded-lg shadow-inner flex items-center gap-3">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-slate-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
      </svg>
      <span class="text-2xl font-mono font-bold tracking-widest">
        {currentTime.toLocaleTimeString('tr-TR')}
      </span>
    </div>
  </div>

  {#if errorMessage}
    <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-r shadow-sm">
      <p class="text-red-700 font-medium">{errorMessage}</p>
    </div>
  {/if}

  <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 items-start">

    <div class="bg-white p-6 rounded-lg shadow-md h-fit">
      <h3 class="text-lg font-bold text-slate-800 mb-4 border-b pb-2">[+] YENİ ZİYARETÇİ KAYDI</h3>
      <form on:submit|preventDefault={checkInVisitor} class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">İsim Soyisim</label>
          <input type="text" bind:value={newFullName} class="w-full border border-slate-300 rounded px-3 py-2" placeholder="Ziyaretçi Adı" required />
        </div>
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Kimi Görecek</label>
          <select bind:value={selectedHostId} class="w-full border border-slate-300 rounded px-3 py-2 bg-white" required>
            <option value="" disabled selected>Personel Seçiniz...</option>
            {#each personnelList as person}
              <option value={person.id}>{person.fullName} - {person.department}</option>
            {/each}
          </select>
        </div>
        <button type="submit" class="w-full bg-green-600 hover:bg-green-700 text-white font-bold py-2 px-4 rounded mt-2 transition-colors">
          GİRİŞ YAP
        </button>
      </form>
    </div>

    <div class="bg-white p-6 rounded-lg shadow-md">
      <h3 class="text-lg font-bold text-slate-800 mb-4 border-b pb-2">BİNADAKİ GÜNCEL ZİYARETÇİLER (CANLI)</h3>
      <div class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
          <tr class="bg-slate-100 text-sm text-slate-600">
            <th class="p-3 border-b">Ziyaretçi</th>
            <th class="p-3 border-b">Kimi Görecek</th>
            <th class="p-3 border-b">Giriş Saati</th>
            <th class="p-3 border-b">Süre</th>
            <th class="p-3 border-b text-center">İşlem</th>
          </tr>
          </thead>
          <tbody>
          {#each visitorList as visitor (visitor.id)}
            <tr class="text-sm border-b hover:bg-slate-50" transition:slide|local>
              <td class="p-3 font-medium">{visitor.fullName}</td>
              <td class="p-3">{visitor.host?.fullName || 'Bilinmiyor'}</td>
              <td class="p-3">{formatTime(visitor.entryTime)}</td>
              <td class="p-3 font-mono text-blue-600 font-semibold">{formatDuration(visitor.entryTime)}</td>
              <td class="p-3 text-center">
                <button on:click={() => checkOutVisitor(visitor.id)} class="bg-orange-500 hover:bg-orange-600 text-white px-3 py-1 rounded text-xs font-bold transition-colors">
                  ÇIKIŞ VER
                </button>
              </td>
            </tr>
          {:else}
            <tr>
              <td colspan="5" class="p-4 text-center text-slate-500 font-medium">İçeride ziyaretçi bulunmamaktadır.</td>
            </tr>
          {/each}
          </tbody>
        </table>
      </div>
    </div>

  </div>
</div>