import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TestingAnalysis } from './testing-analysis';

describe('TestingAnalysis', () => {
  let component: TestingAnalysis;
  let fixture: ComponentFixture<TestingAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestingAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TestingAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
