import { Component, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import type { App } from '../app';

@Component({
  imports: [FormsModule],
  selector: 'app-consumer-workspace',
  styleUrl: './consumer-workspace.component.css',
  templateUrl: './consumer-workspace.component.html',
})
export class ConsumerWorkspaceComponent {
  @Input({ required: true }) controller!: App;
}
