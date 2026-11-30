package com.example.individual;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    String[] register;
    int[] idList;
    ListView ListView01;
    protected Cursor cursor;
    DataHelper dbcenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbcenter = new DataHelper(this);
        RefreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    // Refresh list
    public void RefreshList() {
        SQLiteDatabase db = dbcenter.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill", null);

        register = new String[cursor.getCount()];
        idList = new int[cursor.getCount()];
        cursor.moveToFirst();

        for (int cc = 0; cc < cursor.getCount(); cc++) {
            cursor.moveToPosition(cc);
            idList[cc] = cursor.getInt(0);

            // Display Month and Final Cost
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);
            register[cc] = month + " - RM " + String.format("%.2f", finalCost);
        }
        cursor.close();

        ListView01 = (ListView) findViewById(R.id.listView1);
        ListView01.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, register));
        ListView01.setSelected(true);

        // Alert Dialog
        ListView01.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                final int selectedId = idList[arg2];
                final CharSequence[] dialogitem = {"View Detail", "Delete Record"};

                AlertDialog.Builder builder = new AlertDialog.Builder(HistoryActivity.this);
                builder.setTitle("Selection");
                builder.setItems(dialogitem, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int item) {
                        switch (item) {
                            case 0:
                    
                                Intent i = new Intent(getApplicationContext(), ViewDetailActivity.class);
                                i.putExtra("id", selectedId);
                                startActivity(i);
                                break;
                            case 1:
                                // Delete record
                                SQLiteDatabase db = dbcenter.getWritableDatabase();
                                db.execSQL("DELETE FROM bill WHERE id = " + selectedId);
                                Toast.makeText(getApplicationContext(), "Data Successfully Removed", Toast.LENGTH_SHORT).show(); // Lab 3 Slide 27
                                RefreshList(); // Refresh list after delete
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        });

        ((ArrayAdapter) ListView01.getAdapter()).notifyDataSetInvalidated(); // Lab 3 Slide 22
    }
}
