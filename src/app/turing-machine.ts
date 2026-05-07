export const BlankTapeSymbol = '_';
export const MachineTapeDelimiter = '111';
export const TransitionDelimiter = '11';
export const TransitionContentDelimiter = '1';

export enum MoveDirection {
  Left,
  Right,
}

export class MoveDirectionParser {
  fromString(s: string): MoveDirection {
    if (s === '0') {
      return MoveDirection.Left;
    } else if (s === '00') {
      return MoveDirection.Right;
    }

    throw new Error('Invalid move direction string: ' + s);
  }
}

export class Transition {
  constructor(
    public sourceState: string = '',
    public inputCharacter: string = '',
    public targetState: string = '',
    public outputCharacter: string = '',
    public moveDirection: MoveDirection = MoveDirection.Left,
  ) {}
}

export class Machine {
  constructor(public transitions: Transition[] = []) {}

  getTransition(sourceState: string, inputCharacter: string): [Transition, boolean] {
    for (const transition of this.transitions) {
      if (transition.sourceState === sourceState && transition.inputCharacter === inputCharacter) {
        return [transition, true];
      }
    }

    return [new Transition(), false];
  }
}

export function getTape(userInput: string): string[] {
  const input = userInput.split(MachineTapeDelimiter);

  if (input.length < 2) {
    throw new Error("invalid input format. Input should be represented as transistions and tape input separated by '111'");
  }

  return input.slice(1).join(MachineTapeDelimiter).split('');
}

export function parseMachine(machineCode: string): Machine {
  let machineArray = machineCode.split(MachineTapeDelimiter)[0];

  if (machineArray.startsWith('1')) {
    machineArray = machineArray.substring(1);
  }

  const transitions = machineArray.split(TransitionDelimiter);
  const transitionList: Transition[] = [];

  for (let i = 0; i < transitions.length; i++) {
    const transition = transitions[i];
    const parts = transition.split(TransitionContentDelimiter);

    if (parts.length !== 5) {
      throw new Error('Invalid transition format: ' + transition);
    }

    const sourceState = parts[0];

    let inputCharacter: string;
    try {
      inputCharacter = parseCharacterFromTransitionInput(parts[1]);
    } catch (err) {
      throw new Error(`Error parsing input character for transition ${i + 1}: ${String(err)}`);
    }

    const targetState = parts[2];

    let outputCharacter: string;
    try {
      outputCharacter = parseCharacterFromTransitionInput(parts[3]);
    } catch (err) {
      throw new Error(`Error parsing output character for transition ${i + 1}: ${String(err)}`);
    }

    let moveDirection: MoveDirection;
    try {
      moveDirection = new MoveDirectionParser().fromString(parts[4]);
    } catch (err) {
      throw new Error(`Error parsing move direction for transition ${i + 1}: ${String(err)}`);
    }

    transitionList.push(new Transition(sourceState, inputCharacter, targetState, outputCharacter, moveDirection));
  }

  return new Machine(transitionList);
}

export function parseCharacterFromTransitionInput(transitionInput: string): string {
  if (transitionInput.length === 0) {
    throw new Error('invalid character string: empty');
  }

  for (const c of transitionInput) {
    if (c !== '0') {
      throw new Error('invalid character string: ' + transitionInput);
    }
  }

  const n = transitionInput.length;

  switch (n) {
    case 1:
      return '0';
    case 2:
      return '1';
    case 3:
      return BlankTapeSymbol;
    case 4:
      return '#';
    case 5:
      return 'A';
    case 6:
      return 'X';
    case 7:
      return 'b';
    default:
      throw new Error('invalid character string: ' + transitionInput);
  }
}

export interface EmulatorSnapshot {
  operationCount: number;
  headPosition: number;
  currentState: string;
  tape: string[];
  halted: boolean;
}

export class TuringMachineEmulator {
  machine = new Machine();
  tape: string[] = [];
  currentState = '0';
  headPosition = 0;
  operationCount = 0;
  halted = false;

  load(machineCode: string): void {
    this.tape = getTape(machineCode);
    this.machine = parseMachine(machineCode);
    this.currentState = '0';
    this.headPosition = 0;
    this.operationCount = 0;
    this.halted = false;
  }

  step(): EmulatorSnapshot {
    if (this.halted) {
      return this.snapshot();
    }

    const inputCharacter = this.tape[this.headPosition];
    const [transition, foundTransition] = this.machine.getTransition(this.currentState, inputCharacter);

    if (foundTransition) {
      this.tape[this.headPosition] = transition.outputCharacter;
      this.moveHead(transition.moveDirection);
      this.currentState = transition.targetState;
      this.operationCount++;
    } else {
      this.halted = true;
    }

    return this.snapshot();
  }

  run(maxSteps = 100000): EmulatorSnapshot {
    let steps = 0;
    while (!this.halted && steps < maxSteps) {
      this.step();
      steps++;
    }

    if (steps >= maxSteps && !this.halted) {
      throw new Error(`Abbruch nach ${maxSteps} Schritten, damit der Browser nicht einfriert.`);
    }

    return this.snapshot();
  }

  moveHead(direction: MoveDirection): void {
    if (direction === MoveDirection.Left) {
      this.headPosition--;
      if (this.headPosition < 0) {
        this.headPosition = 0;
        this.tape.unshift(BlankTapeSymbol);
      }
    } else if (direction === MoveDirection.Right) {
      this.headPosition++;
      if (this.headPosition >= this.tape.length) {
        this.tape.push(BlankTapeSymbol);
      }
    }
  }

  snapshot(): EmulatorSnapshot {
    return {
      operationCount: this.operationCount,
      headPosition: this.headPosition,
      currentState: this.currentState,
      tape: [...this.tape],
      halted: this.halted,
    };
  }
}
