import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BlankTapeSymbol, EmulatorSnapshot, TuringMachineEmulator } from './turing-machine';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  machineCode = '';
  wordInput = '';

  private presets: Record<string, { machine: string; word: string }> = {
    t1: {
      machine: '010010001010011000101010010110001001001010011000100010001010',
      word: '1011',
    },
    t2: {
      machine: '1010010100100110101000101001100010010100100110001010010100',
      word: '1011',
    },
    n2: {
      machine: '010010001000001001101000010000000100001001101000100100010011000100100010010011000100010000100001001100010000100000100001001100001000100000010010110000010010000010010011000001000100000010010110000001001000000100101100000010000100000010000101100000010000010100000100110000000100100000001001001100000001000100000000100001011000000001001000000001001011000000001000010000000010000101100000000100000100000000100000101100000000100000010000000010000001011000000001000100000000010001001100000000010000001000000000100000010011000000000100000100000000001000000100110000000001000010000000000000001000101100000000001000001000000000010000010011000000000010000100000000000100001001100000000000100100000000000010000000100110000000000010000000100000000000100000001001100000000000100001000000000000001000010110000000000001001000000000000100100110000000000001000000010000000000001000000010011000000000000100001000000000000100001001100000000000010001000000000000010010110000000000000100100000000000001001011000000000000010000100000000000001000010110000000000000100000001000000000001000000010011000000000000001000000010000000000000010010110000000000000010000100000000100001011000000000000000100000010000000000000001000101100000000000000010001000000000000000010001001100000000000000001000100000000000000001000100110000000000000000100100000000000000001000100110000000000000000100001001000100',
      word: '11',
    },
  };

  applyPreset(key: string): void {
    const p = this.presets[key];
    if (!p) return;
    this.stopRun();
    this.machineCode = p.machine;
    this.wordInput = p.word;
    this.snapshot = null;
    this.loaded = false;
    this.errorMessage = '';
    this.statusMessage = 'Bereit.';
  }
  statusMessage = 'Bereit.';
  errorMessage = '';
  emulator = new TuringMachineEmulator();
  snapshot: EmulatorSnapshot | null = null;
  loaded = false;
  running = false;
  maxSteps = 100000;
  private runInterval: ReturnType<typeof setInterval> | null = null;
  private stepCount = 0;

  get combinedInput(): string {
    return this.machineCode.trim() + '111' + this.wordInput.trim();
  }

  load(): void {
    this.errorMessage = '';
    try {
      this.emulator.load(this.combinedInput);
      this.snapshot = this.emulator.snapshot();
      this.loaded = true;
      this.statusMessage = 'Maschine geladen.';
    } catch (err) {
      this.errorMessage = String(err);
      this.loaded = false;
      this.snapshot = null;
    }
  }

  step(): void {
    if (!this.loaded) {
      this.load();
    }

    if (!this.loaded) {
      return;
    }

    this.errorMessage = '';
    try {
      this.snapshot = this.emulator.step();
      this.statusMessage = this.snapshot.halted ? 'Maschine angehalten.' : 'Ein Schritt ausgeführt.';
    } catch (err) {
      this.errorMessage = String(err);
    }
  }

  run(): void {
    if (!this.loaded) {
      this.load();
    }

    if (!this.loaded) {
      return;
    }

    this.errorMessage = '';
    this.running = true;
    this.stepCount = 0;

    this.runInterval = setInterval(() => {
      try {
        this.snapshot = this.emulator.step();
        this.stepCount++;
        this.statusMessage = `Schritt ${this.stepCount}…`;

        if (this.snapshot.halted || this.stepCount >= this.maxSteps) {
          this.stopRun();
          this.statusMessage = this.snapshot.halted ? 'Maschine angehalten.' : 'Run beendet.';
        }
      } catch (err) {
        this.errorMessage = String(err);
        this.stopRun();
      }
    }, 100);
  }

  stopRun(): void {
    if (this.runInterval !== null) {
      clearInterval(this.runInterval);
      this.runInterval = null;
    }
    this.running = false;
  }

  reset(): void {
    this.stopRun();
    this.load();
  }

  clear(): void {
    this.stopRun();
    this.machineCode = '';
    this.wordInput = '';
    this.snapshot = null;
    this.loaded = false;
    this.errorMessage = '';
    this.statusMessage = 'Bereit.';
  }

  getVisibleTape(): { index: number; value: string; isHead: boolean }[] {
    if (!this.snapshot) {
      return [];
    }

    const cells = [];
    for (let offset = -15; offset <= 15; offset++) {
      const tapeIndex = this.snapshot.headPosition + offset;
      const value = tapeIndex < 0 || tapeIndex >= this.snapshot.tape.length
        ? BlankTapeSymbol
        : this.snapshot.tape[tapeIndex];

      cells.push({
        index: tapeIndex,
        value,
        isHead: offset === 0,
      });
    }

    return cells;
  }

  getResultTape(): string {
    return this.snapshot ? this.snapshot.tape.join('') : '';
  }

  getCurrentStateLabel(): string {
    return this.snapshot ? `q${this.snapshot.currentState.length}` : '-';
  }
}
