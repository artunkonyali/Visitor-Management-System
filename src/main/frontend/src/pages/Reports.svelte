<script>
  import { onMount } from 'svelte';
  import Chart from 'chart.js/auto'; // Required import
  import { get } from 'svelte/store';
  import { auth } from '../lib/auth.js';

  let allVisitors = [];
  let isLoading = true;
  let errorMessage = '';
  let searchQuery = '';


  let barCanvas;
  let lineCanvas;
  //init
  let barChartInstance = null;
  let lineChartInstance = null;

  onMount(async () => {
    try {
      const token = get(auth).token;
      const res = await fetch('/api/visitors', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      if (res.ok) {
        allVisitors = await res.json();
        renderCharts();
      } else {
        errorMessage = 'Veriler yüklenirken hata oluştu.';
      }
    } catch (error) {
      errorMessage = 'Sunucuya ulaşılamadı.';
    } finally {
      isLoading = false;
    }
  });

  $: totalVisitors = allVisitors.length;
  $: currentlyInside = allVisitors.filter(v => v.isInside).length;
  $: averageStay = (() => {
    // Only calculate for visitors who have actually left
    const completedVisits = allVisitors.filter(v => !v.isInside && v.entryTime && v.exitTime);
    if (completedVisits.length === 0) return 0;

    let totalMinutes = 0;
    completedVisits.forEach(v => {
      const entry = new Date(v.entryTime).getTime();
      const exit = new Date(v.exitTime).getTime();
      totalMinutes += (exit - entry) / 60000; // Convert milliseconds to minutes
    });

    return Math.round(totalMinutes / completedVisits.length);
  })();

  $: filteredVisitors = allVisitors.filter(v => {
    const search = searchQuery.toLowerCase();
    const visitorName = (v.fullName || '').toLowerCase();
    const hostName = (v.host?.fullName || '').toLowerCase();
    return visitorName.includes(search) || hostName.includes(search);
  });

  function renderCharts() {
    if (!barCanvas || !lineCanvas) return; // Safety check

    // Destroy old charts
    if (barChartInstance) barChartInstance.destroy();
    if (lineChartInstance) lineChartInstance.destroy();

    const hostCounts = {};
    allVisitors.forEach(v => {
      const hostName = v.host?.fullName || 'Bilinmeyen Personel';
      hostCounts[hostName] = (hostCounts[hostName] || 0) + 1;
    });

    //Sort into array
    const sortedHosts = Object.entries(hostCounts).sort((a, b) => b[1] - a[1]);

    const top5Hosts = sortedHosts.slice(0, 5);
    const hostLabels = top5Hosts.map(item => item[0]);
    const hostData = top5Hosts.map(item => item[1]);

    const dayCounts = { 1: 0, 2: 0, 3: 0, 4: 0, 5: 0 };

    allVisitors.forEach(v => {
      if (v.entryTime) {
        const date = new Date(v.entryTime);
        const dayOfWeek = date.getDay();
        // Only count Monday(1) through Friday(5)
        if (dayOfWeek >= 1 && dayOfWeek <= 5) {
          dayCounts[dayOfWeek]++;
        }
      }
    });

    const weeklyData = [
      dayCounts[1], // Monday
      dayCounts[2], // Tuesday
      dayCounts[3], // Wednesday
      dayCounts[4], // Thursday
      dayCounts[5]  // Friday
    ];


    barChartInstance = new Chart(barCanvas, {
      type: 'bar',
      data: {
        labels: hostLabels.length > 0 ? hostLabels : ['Veri Yok'], // Fallback if DB is empty
        datasets: [{
          label: 'Toplam Ziyaretçi',
          data: hostData.length > 0 ? hostData : [0],
          backgroundColor: 'rgba(37, 99, 235, 0.8)',
          borderRadius: 4
        }]
      },
      options: { responsive: true, plugins: { legend: { display: false } } }
    });

    lineChartInstance = new Chart(lineCanvas, {
      type: 'line',
      data: {
        labels: ['Pzt', 'Sal', 'Çar', 'Per', 'Cum'],
        datasets: [{
          label: 'Günlük Ziyaretçi',
          data: weeklyData,
          borderColor: 'rgba(239, 68, 68, 1)',
          backgroundColor: 'rgba(239, 68, 68, 0.1)',
          borderWidth: 2, fill: true, tension: 0.3
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } // Force whole numbers
      }
    });
  }

  // Helper for the HTML Table
  function formatDateTime(timeString) {
    if (!timeString) return '-';
    return new Date(timeString).toLocaleString('tr-TR', {
      day: '2-digit', month: '2-digit', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
</script>

<div class="p-8">
  <div class="bg-white p-6 rounded-lg shadow-md mb-8">
    <h2 class="text-xl font-bold text-slate-800 border-b pb-4 mb-4">SİSTEM RAPORLARI</h2>

    <!-- Özet Kartları -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="bg-blue-50 border border-blue-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Toplam Ziyaretçi</div>
        <div class="text-3xl font-bold text-blue-600">{totalVisitors}</div>
      </div>
      <div class="bg-green-50 border border-green-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Şu An İçeride</div>
        <div class="text-3xl font-bold text-green-600">{currentlyInside}</div>
      </div>
      <div class="bg-purple-50 border border-purple-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Ortalama Kalış Süresi</div>
        <div class="text-3xl font-bold text-purple-600">{averageStay}dk</div>
      </div>
    </div>

    <!-- Grafikler -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">

      <!-- Bar Chart -->
      <div class="border border-slate-200 p-4 rounded-lg">
        <h3 class="text-center font-semibold text-slate-700 mb-4">EN ÇOK ZİYARET EDİLENLER</h3>
        <canvas bind:this={barCanvas}></canvas>
      </div>

      <!-- Line Chart -->
      <div class="border border-slate-200 p-4 rounded-lg">
        <h3 class="text-center font-semibold text-slate-700 mb-4">HAFTALIK TRAFİK</h3>
        <canvas bind:this={lineCanvas}></canvas>
      </div>

    </div>
  </div>
</div>