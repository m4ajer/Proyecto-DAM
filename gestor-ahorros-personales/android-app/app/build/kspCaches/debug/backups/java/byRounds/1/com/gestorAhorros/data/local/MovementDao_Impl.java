package com.gestorAhorros.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gestorAhorros.data.model.Movement;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MovementDao_Impl implements MovementDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Movement> __insertionAdapterOfMovement;

  private final EntityDeletionOrUpdateAdapter<Movement> __deletionAdapterOfMovement;

  private final EntityDeletionOrUpdateAdapter<Movement> __updateAdapterOfMovement;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public MovementDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMovement = new EntityInsertionAdapter<Movement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `movements` (`id`,`userId`,`categoryId`,`descripcion`,`importe`,`tipo`,`fecha`,`notas`,`categoriaNombre`,`categoriaIcono`,`categoriaColor`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Movement entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindLong(3, entity.getCategoryId());
        statement.bindString(4, entity.getDescripcion());
        statement.bindDouble(5, entity.getImporte());
        statement.bindString(6, entity.getTipo());
        statement.bindString(7, entity.getFecha());
        statement.bindString(8, entity.getNotas());
        if (entity.getCategoriaNombre() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCategoriaNombre());
        }
        if (entity.getCategoriaIcono() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getCategoriaIcono());
        }
        if (entity.getCategoriaColor() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getCategoriaColor());
        }
      }
    };
    this.__deletionAdapterOfMovement = new EntityDeletionOrUpdateAdapter<Movement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `movements` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Movement entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfMovement = new EntityDeletionOrUpdateAdapter<Movement>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `movements` SET `id` = ?,`userId` = ?,`categoryId` = ?,`descripcion` = ?,`importe` = ?,`tipo` = ?,`fecha` = ?,`notas` = ?,`categoriaNombre` = ?,`categoriaIcono` = ?,`categoriaColor` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Movement entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getUserId());
        statement.bindLong(3, entity.getCategoryId());
        statement.bindString(4, entity.getDescripcion());
        statement.bindDouble(5, entity.getImporte());
        statement.bindString(6, entity.getTipo());
        statement.bindString(7, entity.getFecha());
        statement.bindString(8, entity.getNotas());
        if (entity.getCategoriaNombre() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCategoriaNombre());
        }
        if (entity.getCategoriaIcono() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getCategoriaIcono());
        }
        if (entity.getCategoriaColor() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getCategoriaColor());
        }
        statement.bindLong(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM movements";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final Movement movement, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMovement.insertAndReturnId(movement);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<Movement> movements,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMovement.insert(movements);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Movement movement, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMovement.handle(movement);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Movement movement, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMovement.handle(movement);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Movement>> getAll() {
    final String _sql = "SELECT * FROM movements ORDER BY fecha DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movements"}, new Callable<List<Movement>>() {
      @Override
      @NonNull
      public List<Movement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfImporte = CursorUtil.getColumnIndexOrThrow(_cursor, "importe");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNotas = CursorUtil.getColumnIndexOrThrow(_cursor, "notas");
          final int _cursorIndexOfCategoriaNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaNombre");
          final int _cursorIndexOfCategoriaIcono = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaIcono");
          final int _cursorIndexOfCategoriaColor = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaColor");
          final List<Movement> _result = new ArrayList<Movement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movement _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpUserId;
            _tmpUserId = _cursor.getInt(_cursorIndexOfUserId);
            final int _tmpCategoryId;
            _tmpCategoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpImporte;
            _tmpImporte = _cursor.getDouble(_cursorIndexOfImporte);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNotas;
            _tmpNotas = _cursor.getString(_cursorIndexOfNotas);
            final String _tmpCategoriaNombre;
            if (_cursor.isNull(_cursorIndexOfCategoriaNombre)) {
              _tmpCategoriaNombre = null;
            } else {
              _tmpCategoriaNombre = _cursor.getString(_cursorIndexOfCategoriaNombre);
            }
            final String _tmpCategoriaIcono;
            if (_cursor.isNull(_cursorIndexOfCategoriaIcono)) {
              _tmpCategoriaIcono = null;
            } else {
              _tmpCategoriaIcono = _cursor.getString(_cursorIndexOfCategoriaIcono);
            }
            final String _tmpCategoriaColor;
            if (_cursor.isNull(_cursorIndexOfCategoriaColor)) {
              _tmpCategoriaColor = null;
            } else {
              _tmpCategoriaColor = _cursor.getString(_cursorIndexOfCategoriaColor);
            }
            _item = new Movement(_tmpId,_tmpUserId,_tmpCategoryId,_tmpDescripcion,_tmpImporte,_tmpTipo,_tmpFecha,_tmpNotas,_tmpCategoriaNombre,_tmpCategoriaIcono,_tmpCategoriaColor);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Movement>> getByTipo(final String tipo) {
    final String _sql = "SELECT * FROM movements WHERE tipo = ? ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, tipo);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movements"}, new Callable<List<Movement>>() {
      @Override
      @NonNull
      public List<Movement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfImporte = CursorUtil.getColumnIndexOrThrow(_cursor, "importe");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNotas = CursorUtil.getColumnIndexOrThrow(_cursor, "notas");
          final int _cursorIndexOfCategoriaNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaNombre");
          final int _cursorIndexOfCategoriaIcono = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaIcono");
          final int _cursorIndexOfCategoriaColor = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaColor");
          final List<Movement> _result = new ArrayList<Movement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movement _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpUserId;
            _tmpUserId = _cursor.getInt(_cursorIndexOfUserId);
            final int _tmpCategoryId;
            _tmpCategoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpImporte;
            _tmpImporte = _cursor.getDouble(_cursorIndexOfImporte);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNotas;
            _tmpNotas = _cursor.getString(_cursorIndexOfNotas);
            final String _tmpCategoriaNombre;
            if (_cursor.isNull(_cursorIndexOfCategoriaNombre)) {
              _tmpCategoriaNombre = null;
            } else {
              _tmpCategoriaNombre = _cursor.getString(_cursorIndexOfCategoriaNombre);
            }
            final String _tmpCategoriaIcono;
            if (_cursor.isNull(_cursorIndexOfCategoriaIcono)) {
              _tmpCategoriaIcono = null;
            } else {
              _tmpCategoriaIcono = _cursor.getString(_cursorIndexOfCategoriaIcono);
            }
            final String _tmpCategoriaColor;
            if (_cursor.isNull(_cursorIndexOfCategoriaColor)) {
              _tmpCategoriaColor = null;
            } else {
              _tmpCategoriaColor = _cursor.getString(_cursorIndexOfCategoriaColor);
            }
            _item = new Movement(_tmpId,_tmpUserId,_tmpCategoryId,_tmpDescripcion,_tmpImporte,_tmpTipo,_tmpFecha,_tmpNotas,_tmpCategoriaNombre,_tmpCategoriaIcono,_tmpCategoriaColor);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Movement>> getByDateRange(final String from, final String to) {
    final String _sql = "SELECT * FROM movements WHERE fecha BETWEEN ? AND ? ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, from);
    _argIndex = 2;
    _statement.bindString(_argIndex, to);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movements"}, new Callable<List<Movement>>() {
      @Override
      @NonNull
      public List<Movement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfImporte = CursorUtil.getColumnIndexOrThrow(_cursor, "importe");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNotas = CursorUtil.getColumnIndexOrThrow(_cursor, "notas");
          final int _cursorIndexOfCategoriaNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaNombre");
          final int _cursorIndexOfCategoriaIcono = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaIcono");
          final int _cursorIndexOfCategoriaColor = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaColor");
          final List<Movement> _result = new ArrayList<Movement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movement _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpUserId;
            _tmpUserId = _cursor.getInt(_cursorIndexOfUserId);
            final int _tmpCategoryId;
            _tmpCategoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpImporte;
            _tmpImporte = _cursor.getDouble(_cursorIndexOfImporte);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNotas;
            _tmpNotas = _cursor.getString(_cursorIndexOfNotas);
            final String _tmpCategoriaNombre;
            if (_cursor.isNull(_cursorIndexOfCategoriaNombre)) {
              _tmpCategoriaNombre = null;
            } else {
              _tmpCategoriaNombre = _cursor.getString(_cursorIndexOfCategoriaNombre);
            }
            final String _tmpCategoriaIcono;
            if (_cursor.isNull(_cursorIndexOfCategoriaIcono)) {
              _tmpCategoriaIcono = null;
            } else {
              _tmpCategoriaIcono = _cursor.getString(_cursorIndexOfCategoriaIcono);
            }
            final String _tmpCategoriaColor;
            if (_cursor.isNull(_cursorIndexOfCategoriaColor)) {
              _tmpCategoriaColor = null;
            } else {
              _tmpCategoriaColor = _cursor.getString(_cursorIndexOfCategoriaColor);
            }
            _item = new Movement(_tmpId,_tmpUserId,_tmpCategoryId,_tmpDescripcion,_tmpImporte,_tmpTipo,_tmpFecha,_tmpNotas,_tmpCategoriaNombre,_tmpCategoriaIcono,_tmpCategoriaColor);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Movement>> getByCategory(final int categoryId) {
    final String _sql = "SELECT * FROM movements WHERE categoryId = ? ORDER BY fecha DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, categoryId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movements"}, new Callable<List<Movement>>() {
      @Override
      @NonNull
      public List<Movement> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoryId");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfImporte = CursorUtil.getColumnIndexOrThrow(_cursor, "importe");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfNotas = CursorUtil.getColumnIndexOrThrow(_cursor, "notas");
          final int _cursorIndexOfCategoriaNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaNombre");
          final int _cursorIndexOfCategoriaIcono = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaIcono");
          final int _cursorIndexOfCategoriaColor = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaColor");
          final List<Movement> _result = new ArrayList<Movement>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movement _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpUserId;
            _tmpUserId = _cursor.getInt(_cursorIndexOfUserId);
            final int _tmpCategoryId;
            _tmpCategoryId = _cursor.getInt(_cursorIndexOfCategoryId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpImporte;
            _tmpImporte = _cursor.getDouble(_cursorIndexOfImporte);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpFecha;
            _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            final String _tmpNotas;
            _tmpNotas = _cursor.getString(_cursorIndexOfNotas);
            final String _tmpCategoriaNombre;
            if (_cursor.isNull(_cursorIndexOfCategoriaNombre)) {
              _tmpCategoriaNombre = null;
            } else {
              _tmpCategoriaNombre = _cursor.getString(_cursorIndexOfCategoriaNombre);
            }
            final String _tmpCategoriaIcono;
            if (_cursor.isNull(_cursorIndexOfCategoriaIcono)) {
              _tmpCategoriaIcono = null;
            } else {
              _tmpCategoriaIcono = _cursor.getString(_cursorIndexOfCategoriaIcono);
            }
            final String _tmpCategoriaColor;
            if (_cursor.isNull(_cursorIndexOfCategoriaColor)) {
              _tmpCategoriaColor = null;
            } else {
              _tmpCategoriaColor = _cursor.getString(_cursorIndexOfCategoriaColor);
            }
            _item = new Movement(_tmpId,_tmpUserId,_tmpCategoryId,_tmpDescripcion,_tmpImporte,_tmpTipo,_tmpFecha,_tmpNotas,_tmpCategoriaNombre,_tmpCategoriaIcono,_tmpCategoriaColor);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTotalIngresosEsteMes(final Continuation<? super Double> $completion) {
    final String _sql = "\n"
            + "        SELECT COALESCE(SUM(importe), 0) FROM movements\n"
            + "        WHERE tipo = 'INGRESO'\n"
            + "          AND strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now')\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalGastosEsteMes(final Continuation<? super Double> $completion) {
    final String _sql = "\n"
            + "        SELECT COALESCE(SUM(importe), 0) FROM movements\n"
            + "        WHERE tipo = 'GASTO'\n"
            + "          AND strftime('%Y-%m', fecha) = strftime('%Y-%m', 'now')\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
