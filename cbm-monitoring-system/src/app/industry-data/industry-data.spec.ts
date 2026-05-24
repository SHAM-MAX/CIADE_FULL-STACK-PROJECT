import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IndustryData } from './industry-data';

describe('IndustryData', () => {
  let component: IndustryData;
  let fixture: ComponentFixture<IndustryData>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IndustryData]
    })
    .compileComponents();

    fixture = TestBed.createComponent(IndustryData);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
