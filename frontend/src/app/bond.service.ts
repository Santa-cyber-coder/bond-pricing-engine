import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface BondRequest {
  issueDate: string;
  maturityDate: string;
  valuationDate: string;
  faceValue: number;
  couponRate: number;
  annualYield: number;
  frequency: string;
  convention: string;
}

export interface CurveBondRequest {
  issueDate: string;
  maturityDate: string;
  valuationDate: string;
  faceValue: number;
  couponRate: number;
  frequency: string;
  convention: string;
}

export interface PricingResult {
  dirtyPrice: number;
  accruedInterest: number;
  cleanPrice: number;
  numberOfPayments: number;
}

export interface RiskResult {
  macaulayDuration: number;
  modifiedDuration: number;
  convexity: number;
}

export interface YieldRequest {
  issueDate: string;
  maturityDate: string;
  valuationDate: string;
  faceValue: number;
  couponRate: number;
  marketDirtyPrice: number;
  frequency: string;
  convention: string;
}

export interface CurvePoint {
  maturityInYears: number;
  zeroRate: number;
}

export interface MarketCurve {
  source: string;
  rateType: string;
  compounding: string;
  observationDate: string;
  pointCount: number;
  points: CurvePoint[];
}

export interface SavedBond {
  bondId: string;
  faceValue: number;
  couponRate: number;
  frequency: string;
  issueDate: string;
  maturityDate: string;
}

@Injectable({ providedIn: 'root' })
export class BondService {
  private http = inject(HttpClient);
  private readonly api = '/api/v1';

  getHealth(): Observable<any> {
    return this.http.get('/actuator/health');
  }

  getStatus(): Observable<any> {
    return this.http.get(`${this.api}/bonds/status`);
  }

  getMarketCurve(): Observable<MarketCurve> {
    return this.http.get<MarketCurve>(
      `${this.api}/market-data/curve/latest`
    );
  }

  priceBond(request: BondRequest): Observable<PricingResult> {
    return this.http.post<PricingResult>(
      `${this.api}/bonds/price`,
      request
    );
  }

  priceWithCurve(request: CurveBondRequest): Observable<PricingResult> {
    return this.http.post<PricingResult>(
      `${this.api}/bonds/price/curve`,
      request
    );
  }

  calculateRisk(request: BondRequest): Observable<RiskResult> {
    return this.http.post<RiskResult>(
      `${this.api}/bonds/risk`,
      request
    );
  }

  calculateYtm(request: YieldRequest): Observable<number> {
    return this.http.post<number>(
      `${this.api}/bonds/yield-to-maturity`,
      request
    );
  }

  saveBond(request: SavedBond): Observable<SavedBond> {
    return this.http.post<SavedBond>(
      `${this.api}/bonds`,
      request
    );
  }

  getBond(bondId: string): Observable<SavedBond> {
    return this.http.get<SavedBond>(
      `${this.api}/bonds/${encodeURIComponent(bondId)}`
    );
  }
}