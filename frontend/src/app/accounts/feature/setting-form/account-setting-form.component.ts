import { Component } from '@angular/core';
import { MatDialog, MatDialogContent, MatDialogModule, MatDialogTitle } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'account-setting-form',
  standalone: true,
  imports: [MatButtonModule, MatDialogModule],
  templateUrl: './account-setting-form.component.html',
  styleUrl: '../../ui/account-form.component.css'
})
export class AccountSettingFormComponent {
  constructor(public dialog: MatDialog) { }

  openDialog() {
    const dialogRef = this.dialog.open(DialogContentDialog);

    dialogRef.afterClosed().subscribe(result => {
      console.log(`Dialog result: ${result}`);
    });
  }

}

@Component({
  selector: 'dialog-content-dialog',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, MatDialogModule, MatButtonModule],
  templateUrl: './dialog-content-dialog.component.html',
})
export class DialogContentDialog {

}


