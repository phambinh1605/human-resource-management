import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TimesheetCheckComponent } from './timesheet-check.component';

describe('TimesheetCheckComponent', () => {
  let component: TimesheetCheckComponent;
  let fixture: ComponentFixture<TimesheetCheckComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TimesheetCheckComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TimesheetCheckComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
