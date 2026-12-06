import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  BondService,
  BondRequest,
  PricingResult,
  RiskResult,
  MarketCurve,
  SavedBond
} from './bond.service';

type Section = 'overview' | 'pricing' | 'risk' | 'ytm' | 'saved';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit {
  private bondService = inject(BondService);

  activeSection: Section = 'overview';

  apiOnline = false;
  loading = false;
  curveLoading = false;

  message = '';
  messageType: 'success' | 'error' = 'success';

  marketCurve: MarketCurve | null = null;
  pricingResult: PricingResult | null = null;
  riskResult: RiskResult | null = null;
  ytmResult: number | null = null;

  savedBond: SavedBond | null = null;
  retrievedBond: SavedBond | null = null;

  pricingMode: 'flat' | 'curve' = 'flat';

  today = new Date().toISOString().slice(0, 10);

  form = {
    issueDate: '2024-01-01',
    maturityDate: '2031-01-01',
    valuationDate: this.today,
    faceValue: 1000,
    couponRate: 6,
    annualYield: 5,
    frequency: 'SEMIANNUAL',
    convention: 'ACT_365_FIXED'
  };

  ytmForm = {
    issueDate: '2024-01-01',
    maturityDate: '2031-01-01',
    valuationDate: this.today,
    faceValue: 1000,
    couponRate: 6,
    marketDirtyPrice: 1040,
    frequency: 'SEMIANNUAL',
    convention: 'ACT_365_FIXED'
  };

  saveForm = {
    bondId: '',
    faceValue: 1000,
    couponRate: 6,
    frequency: 'SEMIANNUAL',
    issueDate: '2024-01-01',
    maturityDate: '2031-01-01'
  };

  lookupId = '';

  ngOnInit(): void {
    this.checkBackend();
    this.loadCurve();
  }

  setSection(section: Section): void {
    this.activeSection = section;
    this.clearMessage();
  }

  checkBackend(): void {
    this.bondService.getHealth().subscribe({
      next: (response) => {
        this.apiOnline = response?.status === 'UP';
      },
      error: () => {
        this.apiOnline = false;
      }
    });
  }

  loadCurve(): void {
    this.curveLoading = true;

    this.bondService.getMarketCurve().subscribe({
      next: (response) => {
        this.marketCurve = response;
        this.curveLoading = false;
      },
      error: (error) => {
        this.curveLoading = false;
        this.showError(this.errorMessage(error));
      }
    });
  }

  calculatePrice(): void {
    if (!this.validateBondForm()) return;

    this.loading = true;
    this.clearResults();

    if (this.pricingMode === 'curve') {
      const request = {
        issueDate: this.form.issueDate,
        maturityDate: this.form.maturityDate,
        valuationDate: this.form.valuationDate,
        faceValue: Number(this.form.faceValue),
        couponRate: Number(this.form.couponRate) / 100,
        frequency: this.form.frequency,
        convention: this.form.convention
      };

      this.bondService.priceWithCurve(request).subscribe({
        next: (result) => {
          this.pricingResult = result;
          this.loading = false;
          this.showSuccess('Treasury-curve bond pricing completed.');
        },
        error: (error) => this.handleError(error)
      });
    } else {
      const request = this.pricingRequest();

      this.bondService.priceBond(request).subscribe({
        next: (result) => {
          this.pricingResult = result;
          this.loading = false;
          this.showSuccess('Bond pricing completed successfully.');
        },
        error: (error) => this.handleError(error)
      });
    }
  }

  calculateRisk(): void {
    if (!this.validateBondForm()) return;

    this.loading = true;
    this.riskResult = null;

    this.bondService.calculateRisk(this.pricingRequest()).subscribe({
      next: (result) => {
        this.riskResult = result;
        this.loading = false;
        this.showSuccess('Risk analytics calculated successfully.');
      },
      error: (error) => this.handleError(error)
    });
  }

  calculateYtm(): void {
    if (
      !this.ytmForm.issueDate ||
      !this.ytmForm.maturityDate ||
      !this.ytmForm.valuationDate ||
      this.ytmForm.faceValue <= 0 ||
      this.ytmForm.marketDirtyPrice <= 0
    ) {
      this.showError('Enter valid dates, face value and market dirty price.');
      return;
    }

    if (
      this.ytmForm.maturityDate <= this.ytmForm.valuationDate ||
      this.ytmForm.issueDate >= this.ytmForm.maturityDate
    ) {
      this.showError('Check the issue, valuation and maturity dates.');
      return;
    }

    this.loading = true;
    this.ytmResult = null;

    const request = {
      issueDate: this.ytmForm.issueDate,
      maturityDate: this.ytmForm.maturityDate,
      valuationDate: this.ytmForm.valuationDate,
      faceValue: Number(this.ytmForm.faceValue),
      couponRate: Number(this.ytmForm.couponRate) / 100,
      marketDirtyPrice: Number(this.ytmForm.marketDirtyPrice),
      frequency: this.ytmForm.frequency,
      convention: this.ytmForm.convention
    };

    this.bondService.calculateYtm(request).subscribe({
      next: (result) => {
        this.ytmResult = Number(result);
        this.loading = false;
        this.showSuccess('Yield to maturity solved successfully.');
      },
      error: (error) => this.handleError(error)
    });
  }

  saveBond(): void {
    if (!this.saveForm.bondId.trim()) {
      this.showError('Enter a unique bond ID.');
      return;
    }

    if (
      this.saveForm.faceValue <= 0 ||
      this.saveForm.couponRate < 0 ||
      this.saveForm.issueDate >= this.saveForm.maturityDate
    ) {
      this.showError('Enter valid bond details and dates.');
      return;
    }

    this.loading = true;

    const request: SavedBond = {
      bondId: this.saveForm.bondId.trim(),
      faceValue: Number(this.saveForm.faceValue),
      couponRate: Number(this.saveForm.couponRate) / 100,
      frequency: this.saveForm.frequency,
      issueDate: this.saveForm.issueDate,
      maturityDate: this.saveForm.maturityDate
    };

    this.bondService.saveBond(request).subscribe({
      next: (result) => {
        this.savedBond = result;
        this.loading = false;
        this.showSuccess('Bond saved successfully in the database.');
      },
      error: (error) => this.handleError(error)
    });
  }

  retrieveBond(): void {
    if (!this.lookupId.trim()) {
      this.showError('Enter a bond ID to retrieve.');
      return;
    }

    this.loading = true;
    this.retrievedBond = null;

    this.bondService.getBond(this.lookupId.trim()).subscribe({
      next: (result) => {
        this.retrievedBond = result;
        this.loading = false;
        this.showSuccess('Bond retrieved from the database.');
      },
      error: (error) => this.handleError(error)
    });
  }

  loadRetrievedBondIntoPricing(): void {
    if (!this.retrievedBond) return;

    this.form.faceValue = this.retrievedBond.faceValue;
    this.form.couponRate = this.retrievedBond.couponRate * 100;
    this.form.frequency = this.retrievedBond.frequency;
    this.form.issueDate = this.retrievedBond.issueDate;
    this.form.maturityDate = this.retrievedBond.maturityDate;

    this.setSection('pricing');
    this.showSuccess('Saved bond details loaded into the pricing form.');
  }

  pricingRequest(): BondRequest {
    return {
      issueDate: this.form.issueDate,
      maturityDate: this.form.maturityDate,
      valuationDate: this.form.valuationDate,
      faceValue: Number(this.form.faceValue),
      couponRate: Number(this.form.couponRate) / 100,
      annualYield: Number(this.form.annualYield) / 100,
      frequency: this.form.frequency,
      convention: this.form.convention
    };
  }

  validateBondForm(): boolean {
    if (
      !this.form.issueDate ||
      !this.form.maturityDate ||
      !this.form.valuationDate ||
      this.form.faceValue <= 0 ||
      this.form.couponRate < 0
    ) {
      this.showError('Please complete all bond fields with valid values.');
      return false;
    }

    if (
      this.form.issueDate >= this.form.maturityDate ||
      this.form.valuationDate >= this.form.maturityDate
    ) {
      this.showError('Maturity date must be after the issue and valuation dates.');
      return false;
    }

    return true;
  }

  clearResults(): void {
    this.pricingResult = null;
    this.riskResult = null;
    this.ytmResult = null;
  }

  get curveBars(): number[] {
    if (!this.marketCurve?.points?.length) return [];

    const rates = this.marketCurve.points.map(
      point => Number(point.zeroRate) * 100
    );

    const maximum = Math.max(...rates, 1);

    return rates.map(rate => Math.max(5, (rate / maximum) * 100));
  }

  formatPercent(value: number | null | undefined): string {
    if (value === null || value === undefined || !Number.isFinite(value)) {
      return '—';
    }

    return `${(value * 100).toFixed(3)}%`;
  }

  formatMoney(value: number | null | undefined): string {
    if (value === null || value === undefined || !Number.isFinite(value)) {
      return '—';
    }

    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 2
    }).format(value);
  }

  showSuccess(message: string): void {
    this.message = message;
    this.messageType = 'success';
  }

  showError(message: string): void {
    this.message = message;
    this.messageType = 'error';
  }

  clearMessage(): void {
    this.message = '';
  }

  handleError(error: any): void {
    this.loading = false;
    this.showError(this.errorMessage(error));
  }

  errorMessage(error: any): string {
    if (error?.status === 0) {
      return 'Cannot connect to the backend. Check that Spring Boot is running on port 8080.';
    }

    if (error?.status === 404) {
      return 'The requested bond was not found.';
    }

    return error?.error?.message ||
      error?.error?.detail ||
      error?.error?.errors?.[0]?.defaultMessage ||
      error?.message ||
      'Something went wrong. Check the backend response.';
  }
}