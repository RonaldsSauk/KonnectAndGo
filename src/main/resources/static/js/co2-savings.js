const C1 = '#3B82F6', C2 = '#FBBF24', C3 = '#1E40AF';
const isLightMode = document.documentElement.classList.contains('light-mode');
const textCol = isLightMode ? '#1F2937' : '#EEEEEE';
const gridCol = isLightMode ? 'rgba(31,41,55,0.1)' : 'rgba(238,238,238,0.12)';
const borderCol = isLightMode ? '#E5E7EB' : '#1f2937';
const tooltipTextCol = '#FFFFFF';

new Chart(document.getElementById('tripsChart'), {
    type: 'doughnut',
    data: {
        labels: ['Trips Created', 'Trips Taken'],
        datasets: [{ data: [STATS.tripsCreated, STATS.tripsTaken],
                     backgroundColor: [C1, C2], borderColor: borderCol, borderWidth: 2 }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol, font: { size: 14 }, padding: 20 } }
        }
    }
});

const transportColors = {
    Car: '#F97316', 'Public Transport': '#EC4899',
    Train: '#A855F7', Bicycle: '#06B6D4', Walk: '#10B981'
};

new Chart(document.getElementById('transportChart'), {
    type: 'doughnut',
    data: {
        labels: STATS.transportLabels,
        datasets: [{
            data: STATS.transportValues,
            backgroundColor: STATS.transportLabels.map(l => transportColors[l] || C1),
            borderColor: borderCol,
            borderWidth: 2
        }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol, font: { size: 14 }, padding: 20 } },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 13 }, titleColor: tooltipTextCol,
                bodyFont: { size: 12 },  bodyColor: tooltipTextCol,
                padding: 10,
                callbacks: {
                    label: ctx => {
                        const total = ctx.dataset.data.reduce((a, b) => a + b, 0);
                        const pct = total ? ((ctx.parsed / total) * 100).toFixed(1) : 0;
                        return ` ${ctx.label}: ${ctx.parsed} trip${ctx.parsed !== 1 ? 's' : ''} (${pct}%)`;
                    }
                }
            }
        }
    }
});

const ctx1 = document.getElementById('co2Chart').getContext('2d');
const gradient1 = ctx1.createLinearGradient(0, 0, 0, 300);
gradient1.addColorStop(0, 'rgba(59, 130, 246, 0.3)');
gradient1.addColorStop(1, 'rgba(59, 130, 246, 0)');

new Chart(document.getElementById('co2Chart'), {
    type: 'line',
    data: {
        labels: STATS.userCo2Labels,
        datasets: [{ label: 'CO2 saved (kg)', data: STATS.userCo2Values,
                     borderColor: C1, backgroundColor: gradient1,
                     tension: 0.4, fill: true, pointRadius: 5, pointBackgroundColor: C1,
                     pointBorderColor: isLightMode ? '#fff' : '#fff', pointBorderWidth: 2, borderWidth: 3 }]
    },
    options: {
        responsive: true,
        plugins: {
            legend: { labels: { color: textCol, font: { size: 14 } } },
            tooltip: {
                backgroundColor: 'rgba(0,0,0,0.8)',
                titleFont: { size: 13 },
                titleColor: tooltipTextCol,
                bodyFont: { size: 12 },
                bodyColor: tooltipTextCol,
                padding: 10
            }
        },
        scales: { x: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol}, beginAtZero:true },
                  y: { ticks:{color:textCol, font:{size:12}}, grid:{color:gridCol}, beginAtZero:true } }
    }
});
