package driver.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import driver.models.Delivery;
import driver.models.OrderItem;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper manages the SQLite database for the Polar Scoop Driver app.
 *
 * Schema:
 *   TABLE deliveries  — one row per delivery stop
 *   TABLE order_items — one row per ice cream line item, linked by delivery_id
 *
 * On first launch (onCreate), 5 mock deliveries with items are seeded.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ---------------------------------------------------------------
    // Database config
    // ---------------------------------------------------------------
    private static final String DB_NAME    = "polar_scoop.db";
    private static final int    DB_VERSION = 1;

    // ---------------------------------------------------------------
    // Table: deliveries
    // ---------------------------------------------------------------
    public static final String TABLE_DELIVERIES      = "deliveries";
    public static final String COL_DEL_ID            = "id";
    public static final String COL_DEL_STORE_NAME    = "store_name";
    public static final String COL_DEL_ADDRESS       = "address";
    public static final String COL_DEL_STATUS        = "status";
    public static final String COL_DEL_FAILED_REASON = "failed_reason";

    private static final String CREATE_TABLE_DELIVERIES =
            "CREATE TABLE " + TABLE_DELIVERIES + " (" +
            COL_DEL_ID            + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_DEL_STORE_NAME    + " TEXT NOT NULL, " +
            COL_DEL_ADDRESS       + " TEXT NOT NULL, " +
            COL_DEL_STATUS        + " TEXT NOT NULL DEFAULT 'PENDING', " +
            COL_DEL_FAILED_REASON + " TEXT" +
            ");";

    // ---------------------------------------------------------------
    // Table: order_items
    // ---------------------------------------------------------------
    public static final String TABLE_ORDER_ITEMS    = "order_items";
    public static final String COL_ITEM_ID          = "id";
    public static final String COL_ITEM_DELIVERY_ID = "delivery_id";
    public static final String COL_ITEM_NAME        = "item_name";
    public static final String COL_ITEM_QUANTITY    = "quantity";

    private static final String CREATE_TABLE_ORDER_ITEMS =
            "CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
            COL_ITEM_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_ITEM_DELIVERY_ID + " INTEGER NOT NULL, " +
            COL_ITEM_NAME        + " TEXT NOT NULL, " +
            COL_ITEM_QUANTITY    + " INTEGER NOT NULL, " +
            "FOREIGN KEY(" + COL_ITEM_DELIVERY_ID + ") REFERENCES " +
            TABLE_DELIVERIES + "(" + COL_DEL_ID + ")" +
            ");";

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ---------------------------------------------------------------
    // Lifecycle
    // ---------------------------------------------------------------

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_DELIVERIES);
        db.execSQL(CREATE_TABLE_ORDER_ITEMS);
        seedMockData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DELIVERIES);
        onCreate(db);
    }

    // ---------------------------------------------------------------
    // Seed Mock Data — 5 stores with multiple items each
    // ---------------------------------------------------------------
    private void seedMockData(SQLiteDatabase db) {

        // --- Store 1: Sandy's Cafe ---
        long d1 = insertDelivery(db, "Sandy's Cafe",
                "12 Harbour View Road, Port Harcourt", Delivery.STATUS_PENDING);
        insertItem(db, d1, "Vanilla Bean Tub (4L)", 5);
        insertItem(db, d1, "Chocolate Fudge Tub (4L)", 3);
        insertItem(db, d1, "Strawberry Swirl Tub (4L)", 2);

        // --- Store 2: The Gelato Garden ---
        long d2 = insertDelivery(db, "The Gelato Garden",
                "47 Aba Road, Rumuola, Port Harcourt", Delivery.STATUS_PENDING);
        insertItem(db, d2, "Pistachio Dream Tub (4L)", 4);
        insertItem(db, d2, "Mango Sorbet Tub (4L)", 6);
        insertItem(db, d2, "Mint Chocolate Chip Tub (4L)", 2);
        insertItem(db, d2, "Cookies & Cream Tub (4L)", 3);

        // --- Store 3: Chilly Willy's Groceries ---
        long d3 = insertDelivery(db, "Chilly Willy's Groceries",
                "8 Rumuola Close, GRA Phase 2", Delivery.STATUS_PENDING);
        insertItem(db, d3, "Vanilla Bean Tub (4L)", 10);
        insertItem(db, d3, "Chocolate Fudge Tub (4L)", 10);
        insertItem(db, d3, "Caramel Crunch Tub (4L)", 5);

        // --- Store 4: Sunrise Restaurant ---
        long d4 = insertDelivery(db, "Sunrise Restaurant",
                "3 Trans-Amadi Industrial Layout", Delivery.STATUS_PENDING);
        insertItem(db, d4, "Rocky Road Tub (4L)", 4);
        insertItem(db, d4, "Lemon Sorbet Tub (4L)", 2);

        // --- Store 5: Blue Ocean Eatery ---
        long d5 = insertDelivery(db, "Blue Ocean Eatery",
                "22 Woji Road, Peter Odili Axis", Delivery.STATUS_PENDING);
        insertItem(db, d5, "Vanilla Bean Tub (4L)", 6);
        insertItem(db, d5, "Coconut Delight Tub (4L)", 4);
        insertItem(db, d5, "Chocolate Fudge Tub (4L)", 4);
        insertItem(db, d5, "Strawberry Swirl Tub (4L)", 3);
    }

    /** Helper: insert a delivery row and return its new row ID */
    private long insertDelivery(SQLiteDatabase db, String store, String address, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_DEL_STORE_NAME, store);
        cv.put(COL_DEL_ADDRESS,    address);
        cv.put(COL_DEL_STATUS,     status);
        return db.insert(TABLE_DELIVERIES, null, cv);
    }

    /** Helper: insert an order item row */
    private void insertItem(SQLiteDatabase db, long deliveryId, String name, int qty) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ITEM_DELIVERY_ID, deliveryId);
        cv.put(COL_ITEM_NAME,        name);
        cv.put(COL_ITEM_QUANTITY,    qty);
        db.insert(TABLE_ORDER_ITEMS, null, cv);
    }

    // ---------------------------------------------------------------
    // Public DAO Methods
    // ---------------------------------------------------------------

    /**
     * Returns all deliveries ordered by status (PENDING first) then by id.
     */
    public List<Delivery> getAllDeliveries() {
        List<Delivery> list = new ArrayList<>();
        SQLiteDatabase db   = getReadableDatabase();

        // Sort: PENDING first, then DELIVERED, then FAILED
        String orderBy = "CASE " + COL_DEL_STATUS +
                " WHEN 'PENDING' THEN 0" +
                " WHEN 'DELIVERED' THEN 1" +
                " ELSE 2 END, " + COL_DEL_ID + " ASC";

        Cursor cursor = db.query(TABLE_DELIVERIES, null, null, null, null, null, orderBy);

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToDelivery(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    /**
     * Returns a single delivery by its id.
     */
    public Delivery getDeliveryById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_DELIVERIES, null,
                COL_DEL_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        Delivery delivery = null;
        if (cursor.moveToFirst()) {
            delivery = cursorToDelivery(cursor);
        }
        cursor.close();
        return delivery;
    }

    /**
     * Returns all order items belonging to a delivery.
     */
    public List<OrderItem> getItemsForDelivery(int deliveryId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db     = getReadableDatabase();

        Cursor cursor = db.query(TABLE_ORDER_ITEMS, null,
                COL_ITEM_DELIVERY_ID + "=?",
                new String[]{String.valueOf(deliveryId)},
                null, null, COL_ITEM_ID + " ASC");

        if (cursor.moveToFirst()) {
            do {
                items.add(cursorToOrderItem(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    /**
     * Updates a delivery's status (and optional failure reason).
     * @return number of rows affected (should be 1)
     */
    public int updateDeliveryStatus(int deliveryId, String newStatus, String failedReason) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_DEL_STATUS,        newStatus);
        cv.put(COL_DEL_FAILED_REASON, failedReason); // null if not failed

        return db.update(TABLE_DELIVERIES, cv,
                COL_DEL_ID + "=?",
                new String[]{String.valueOf(deliveryId)});
    }

    // ---------------------------------------------------------------
    // Cursor helpers
    // ---------------------------------------------------------------

    private Delivery cursorToDelivery(Cursor c) {
        Delivery d = new Delivery();
        d.setId(           c.getInt(   c.getColumnIndexOrThrow(COL_DEL_ID)));
        d.setStoreName(    c.getString(c.getColumnIndexOrThrow(COL_DEL_STORE_NAME)));
        d.setAddress(      c.getString(c.getColumnIndexOrThrow(COL_DEL_ADDRESS)));
        d.setStatus(       c.getString(c.getColumnIndexOrThrow(COL_DEL_STATUS)));
        d.setFailedReason( c.getString(c.getColumnIndexOrThrow(COL_DEL_FAILED_REASON)));
        return d;
    }

    private OrderItem cursorToOrderItem(Cursor c) {
        OrderItem item = new OrderItem();
        item.setId(         c.getInt(   c.getColumnIndexOrThrow(COL_ITEM_ID)));
        item.setDeliveryId( c.getInt(   c.getColumnIndexOrThrow(COL_ITEM_DELIVERY_ID)));
        item.setItemName(   c.getString(c.getColumnIndexOrThrow(COL_ITEM_NAME)));
        item.setQuantity(   c.getInt(   c.getColumnIndexOrThrow(COL_ITEM_QUANTITY)));
        return item;
    }
}
