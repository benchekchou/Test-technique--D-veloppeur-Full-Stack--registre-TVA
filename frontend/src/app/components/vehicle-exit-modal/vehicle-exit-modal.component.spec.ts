import { ComponentFixture, TestBed } from '@angular/core/testing';
import { VehicleExitModalComponent } from './vehicle-exit-modal.component';
describe('VehicleExitModalComponent', () => {
  let component: VehicleExitModalComponent;
  let fixture: ComponentFixture<VehicleExitModalComponent>;
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [VehicleExitModalComponent]
    })
    .compileComponents();
    fixture = TestBed.createComponent(VehicleExitModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });
  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

