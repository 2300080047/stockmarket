import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler,
} from 'chart.js';
import { Line } from 'react-chartjs-2';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

export default function PriceChart({ ticks }) {
  if (!ticks || ticks.length === 0) return null;

  const data = {
    labels: ticks.map((t) => t.time),
    datasets: [
      {
        label: 'Stock Price',
        data: ticks.map((t) => Number(t.price)),
        borderColor: '#0d6efd',
        backgroundColor: 'rgba(13, 110, 253, 0.1)',
        fill: true,
        tension: 0.3,
        pointRadius: 4,
        pointHoverRadius: 6,
      },
    ],
  };

  const options = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false },
      title: {
        display: true,
        text: 'Price Over Time',
        font: { size: 16, weight: '600' },
      },
    },
    scales: {
      y: {
        beginAtZero: false,
        grid: { color: '#f1f5f9' },
      },
      x: {
        grid: { display: false },
      },
    },
  };

  return (
    <div className="chart-container" style={{ height: '320px' }}>
      <Line data={data} options={options} />
    </div>
  );
}
