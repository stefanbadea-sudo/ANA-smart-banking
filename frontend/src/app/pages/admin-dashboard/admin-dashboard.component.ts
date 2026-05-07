import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';
import { NgxChartsModule } from '@swimlane/ngx-charts';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, NgxChartsModule],
  templateUrl: './admin-dashboard.component.html'
})
export class AdminDashboardComponent implements OnInit {
  private apiService = inject(ApiService);

  stats: any = null;
  chartData: any[] = [];
  view: [number, number] = [700, 400];

  showXAxis = true;
  showYAxis = true;
  gradient = false;
  showLegend = true;
  showXAxisLabel = true;
  xAxisLabel = 'Segment vârstă';
  showYAxisLabel = true;
  yAxisLabel = 'Sumă ($)';
  colorScheme: any = { domain: ['#3b82f6', '#10b981', '#ef4444'] };

  ngOnInit() {
    this.apiService.getAdminStats().subscribe({
      next: (res) => { this.stats = res; this.formatChartData(); },
      error: (err) => console.error(err)
    });
  }

  formatChartData() {
    if (!this.stats?.segments) return;
    this.chartData = Object.entries(this.stats.segments).map(([segment, dataObj]: [string, any]) => ({
      name: segment,
      series: [
        { name: 'Salariu mediu', value: dataObj.avgSalary || 0 },
        { name: 'Sold mediu',    value: dataObj.avgBalance || 0 },
        { name: 'Cheltuieli',    value: dataObj.avgExpenses || 0 }
      ]
    }));
  }
}
