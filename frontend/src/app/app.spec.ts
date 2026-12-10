import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(App);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('shows flight inspiration and switches to stays', () => {
    expect(fixture.nativeElement.querySelectorAll('.offer-card').length).toBe(3);

    fixture.nativeElement.querySelectorAll('[role="tab"]')[1].click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('#offers-title').textContent).toContain('Stay a little longer');
    expect(fixture.nativeElement.querySelectorAll('.offer-card').length).toBe(3);
    expect(fixture.nativeElement.textContent).toContain('Casa Mãe');
  });

  it('loads filtered offers from the search API', () => {
    const destination = fixture.nativeElement.querySelector('[aria-label="Destination"]') as HTMLInputElement;
    destination.value = 'Lisbon';
    destination.dispatchEvent(new Event('input'));
    fixture.nativeElement.querySelector('.search-button').click();

    const request = http.expectOne((entry) => entry.url === '/api/search');
    expect(request.request.params.get('type')).toBe('FLIGHT');
    expect(request.request.params.get('destination')).toBe('Lisbon');
    request.flush([{
      id: 'flight-lisbon',
      title: 'Lisbon, Portugal',
      description: 'Round trip from New York',
      price: 429,
      type: 'FLIGHT',
    }]);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('.offer-card').length).toBe(1);
    expect(fixture.nativeElement.textContent).toContain('Lisbon, Portugal');
  });
});
