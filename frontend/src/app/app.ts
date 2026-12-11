import { Component, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { switchMap } from 'rxjs';

type TravelMode = 'flights' | 'stays';
const savedOffersStorageKey = 'elsewhere.saved-offers';

function readSavedOfferIds(): Set<string> {
  try {
    const stored: unknown = JSON.parse(globalThis.localStorage?.getItem(savedOffersStorageKey) ?? '[]');
    return Array.isArray(stored) ? new Set(stored.filter((id): id is string => typeof id === 'string')) : new Set();
  } catch {
    return new Set();
  }
}

interface Offer {
  id: string;
  title: string;
  subtitle: string;
  price: number;
  image: string;
  type: TravelMode;
  badge?: string;
}

interface CatalogOffer {
  id: string;
  title: string;
  description: string;
  price: number;
  type: string;
}

interface BookingResponse {
  id: string;
  totalAmount: number;
}

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly http = inject(HttpClient);
  protected readonly mode = signal<TravelMode>('flights');
  protected readonly destination = signal('');
  protected readonly searched = signal(false);
  protected readonly savedOnly = signal(false);
  protected readonly savedOfferIds = signal(readSavedOfferIds());
  protected readonly bookedOffer = signal<string | null>(null);
  protected readonly toast = signal('');
  protected readonly authOpen = signal(false);
  protected readonly authMode = signal<'login' | 'register'>('login');
  protected readonly accountEmail = signal('');
  private readonly accessToken = signal('');
  private readonly bookingKeys = new Map<string, string>();
  protected authName = '';
  protected authEmail = '';
  protected authPassword = '';

  private readonly inspiration: Offer[] = [
    {
      id: 'flight-lisbon',
      title: 'Lisbon, Portugal',
      subtitle: 'Pastel mornings, tiled streets',
      price: 429,
      image: 'https://images.unsplash.com/photo-1555881400-74d7acaacd8b?auto=format&fit=crop&w=1000&q=85',
      type: 'flights',
      badge: 'BEST VALUE',
    },
    {
      id: 'flight-kyoto',
      title: 'Kyoto, Japan',
      subtitle: 'A slower kind of wonder',
      price: 748,
      image: 'https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?auto=format&fit=crop&w=1000&q=85',
      type: 'flights',
    },
    {
      id: 'flight-cape-town',
      title: 'Cape Town, South Africa',
      subtitle: 'Where mountain meets sea',
      price: 896,
      image: 'https://images.unsplash.com/photo-1580060839134-75a5edca2e99?auto=format&fit=crop&w=1000&q=85',
      type: 'flights',
      badge: 'TRAVELLER FAVOURITE',
    },
    {
      id: 'stay-casa-mae',
      title: 'Casa Mãe',
      subtitle: 'Lagos, Portugal · Boutique hotel',
      price: 184,
      image: 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=1000&q=85',
      type: 'stays',
      badge: 'GUEST FAVOURITE',
    },
    {
      id: 'stay-the-audo',
      title: 'The Audo',
      subtitle: 'Copenhagen, Denmark · Design hotel',
      price: 236,
      image: 'https://images.unsplash.com/photo-1611892440504-42a792e24d32?auto=format&fit=crop&w=1000&q=85',
      type: 'stays',
    },
    {
      id: 'stay-bawah',
      title: 'Bawah Reserve',
      subtitle: 'Anambas Islands · Private island',
      price: 612,
      image: 'https://images.unsplash.com/photo-1573843981267-be1999ff37cd?auto=format&fit=crop&w=1000&q=85',
      type: 'stays',
      badge: 'RARE FIND',
    },
  ];

  private readonly catalog = signal<Offer[]>(this.inspiration);

  protected readonly visibleOffers = computed(() => {
    const type = this.mode();
    const query = this.destination().trim().toLowerCase();
    const candidates = this.savedOnly()
      ? this.inspiration.filter((offer) => this.savedOfferIds().has(offer.id))
      : this.catalog();
    return candidates.filter((offer) => {
      const matchesMode = offer.type === type;
      const matchesDestination = !this.searched() || !query ||
        `${offer.title} ${offer.subtitle}`.toLowerCase().includes(query);
      const matchesSaved = !this.savedOnly() || this.savedOfferIds().has(offer.id);
      return matchesMode && matchesDestination && matchesSaved;
    });
  });

  protected readonly savedCount = computed(() => this.savedOfferIds().size);

  protected isSaved(offerId: string): boolean {
    return this.savedOfferIds().has(offerId);
  }

  protected toggleSaved(offerId: string): void {
    const next = new Set(this.savedOfferIds());
    if (next.has(offerId)) next.delete(offerId);
    else next.add(offerId);
    this.savedOfferIds.set(next);
    try {
      globalThis.localStorage?.setItem(savedOffersStorageKey, JSON.stringify([...next]));
    } catch {
      this.toast.set('Saved for this visit. Browser storage is unavailable.');
      window.setTimeout(() => this.toast.set(''), 3200);
    }
  }

  protected swapRoute(origin: HTMLInputElement, destination: HTMLInputElement): void {
    const previousOrigin = origin.value;
    origin.value = destination.value;
    destination.value = previousOrigin;
  }

  protected showSavedOffers(showSaved: boolean): void {
    this.savedOnly.set(showSaved);
  }

  protected setMode(mode: TravelMode): void {
    this.mode.set(mode);
    this.searched.set(false);
    this.bookedOffer.set(null);
    this.catalog.set(this.inspiration.filter((offer) => offer.type === mode));
  }

  protected search(destination: string): void {
    this.savedOnly.set(false);
    this.destination.set(destination);
    this.searched.set(true);
    this.bookedOffer.set(null);
    const type = this.mode() === 'flights' ? 'FLIGHT' : 'STAY';
    const params: Record<string, string> = { type };
    if (destination.trim()) params['destination'] = destination.trim();
    this.http.get<CatalogOffer[]>('/api/search', { params }).subscribe({
      next: (offers) => this.catalog.set(offers.map((offer) => {
        const inspiration = this.inspiration.find((item) => item.id === offer.id);
        return {
          ...offer,
          subtitle: offer.description,
          type: this.mode(),
          image: inspiration?.image ?? '',
          badge: inspiration?.badge,
        };
      })),
    });
  }

  protected book(offer: Offer): void {
    const token = this.accessToken();
    if (!token) {
      this.authOpen.set(true);
      this.toast.set('Sign in to continue with your booking.');
      return;
    }
    const idempotencyKey = this.bookingKeys.get(offer.id) ?? crypto.randomUUID();
    this.bookingKeys.set(offer.id, idempotencyKey);
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Idempotency-Key': idempotencyKey,
    });
    this.http.post<BookingResponse>('/api/bookings', {
      offerId: offer.id,
      type: this.mode() === 'flights' ? 'FLIGHT' : 'STAY',
    }, { headers }).pipe(switchMap((booking) => this.http.post('/api/payments', {
      bookingId: booking.id,
      currency: 'USD',
    }, { headers: headers.set('Idempotency-Key', `${idempotencyKey}-payment`) }))).subscribe({
      next: () => {
        this.bookingKeys.delete(offer.id);
        this.bookedOffer.set(offer.id);
        this.toast.set('Booking created; demo payment simulated.');
        window.setTimeout(() => this.toast.set(''), 4000);
      },
      error: () => {
        this.toast.set('Booking services are unavailable. Please try again shortly.');
        window.setTimeout(() => this.toast.set(''), 4000);
      },
    });
  }

  protected authenticate(): void {
    const login = () => this.http.post<{ accessToken: string }>('/api/users/login', {
      email: this.authEmail,
      password: this.authPassword,
    });
    const request = this.authMode() === 'register'
      ? this.http.post('/api/users/register', {
          name: this.authName,
          email: this.authEmail,
          password: this.authPassword,
        }).pipe(switchMap(() => login()))
      : login();

    request.subscribe({
      next: (session) => {
        this.accessToken.set(session.accessToken);
        this.accountEmail.set(this.authEmail.trim());
        this.authOpen.set(false);
        this.authPassword = '';
        this.toast.set('You are signed in. Your next trip is waiting.');
        window.setTimeout(() => this.toast.set(''), 3200);
      },
      error: () => {
        this.toast.set(this.authMode() === 'register'
          ? 'Could not create your account. Check your details and try again.'
          : 'Sign in failed. Check your email and password.');
        window.setTimeout(() => this.toast.set(''), 4000);
      },
    });
  }
}
