<script>
  import { onMount } from 'svelte';
  import Chart from 'chart.js/auto';

  // Svelte canvas bindings
  let barCanvas;
  let lineCanvas;

  onMount(() => {
    // EN ÇOK ZİYARET EDİLENLER (Bar Chart)
    new Chart(barCanvas, {
      type: 'bar',
      data: {
        labels: ['Ahmet Demir', 'Mehmet Can', 'Selin Ak', 'Elif Yılmaz'],
        datasets: [{
          label: 'Ziyaretçi Sayısı',
          data: [45, 32, 28, 15],
          backgroundColor: 'rgba(37, 99, 235, 0.8)', // Tailwind blue-600
          borderRadius: 4
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { display: false }
        }
      }
    });

    // HAFTALIK TRAFİK (Line Chart)
    new Chart(lineCanvas, {
      type: 'line',
      data: {
        labels: ['Pzt', 'Sal', 'Çar', 'Per', 'Cum'],
        datasets: [{
          label: 'Günlük Ziyaretçi',
          data: [12, 19, 15, 25, 22],
          borderColor: 'rgba(239, 68, 68, 1)', // Tailwind red-500
          backgroundColor: 'rgba(239, 68, 68, 0.1)',
          borderWidth: 2,
          fill: true,
          tension: 0.3
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { display: false }
        }
      }
    });
  });
</script>

<div class="p-8">
  <div class="bg-white p-6 rounded-lg shadow-md mb-8">
    <h2 class="text-xl font-bold text-slate-800 border-b pb-4 mb-4">SİSTEM RAPORLARI</h2>

    <!-- Özet Kartları -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <div class="bg-blue-50 border border-blue-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Toplam Ziyaretçi</div>
        <div class="text-3xl font-bold text-blue-600">120</div>
      </div>
      <div class="bg-green-50 border border-green-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Şu An İçeride</div>
        <div class="text-3xl font-bold text-green-600">5</div>
      </div>
      <div class="bg-purple-50 border border-purple-100 p-6 rounded-lg text-center">
        <div class="text-slate-500 text-sm font-semibold mb-1">Ortalama Kalış Süresi</div>
        <div class="text-3xl font-bold text-purple-600">40dk</div>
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