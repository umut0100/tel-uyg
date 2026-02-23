package com.example.myapp.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.myapp.data.model.Habit;
import com.example.myapp.data.model.Period;
import java.lang.Class;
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
public final class HabitDao_Impl implements HabitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Habit> __insertionAdapterOfHabit;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Habit> __deletionAdapterOfHabit;

  private final EntityDeletionOrUpdateAdapter<Habit> __updateAdapterOfHabit;

  private final SharedSQLiteStatement __preparedStmtOfResetDailyCompletions;

  private final SharedSQLiteStatement __preparedStmtOfCompleteHabit;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCompletedTimes;

  private final SharedSQLiteStatement __preparedStmtOfResetStreak;

  public HabitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHabit = new EntityInsertionAdapter<Habit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `habits` (`id`,`name`,`description`,`period`,`currentStreak`,`bestStreak`,`isCompletedToday`,`totalCompletions`,`createdAt`,`lastCompletedAt`,`nextDueAt`,`scheduledTimes`,`completedTimes`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Habit entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDescription());
        final String _tmp = __converters.fromPeriod(entity.getPeriod());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getCurrentStreak());
        statement.bindLong(6, entity.getBestStreak());
        final int _tmp_1 = entity.isCompletedToday() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getTotalCompletions());
        statement.bindLong(9, entity.getCreatedAt());
        if (entity.getLastCompletedAt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getLastCompletedAt());
        }
        statement.bindLong(11, entity.getNextDueAt());
        final String _tmp_2 = __converters.fromStringList(entity.getScheduledTimes());
        statement.bindString(12, _tmp_2);
        final String _tmp_3 = __converters.fromStringList(entity.getCompletedTimes());
        statement.bindString(13, _tmp_3);
      }
    };
    this.__deletionAdapterOfHabit = new EntityDeletionOrUpdateAdapter<Habit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `habits` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Habit entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfHabit = new EntityDeletionOrUpdateAdapter<Habit>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `habits` SET `id` = ?,`name` = ?,`description` = ?,`period` = ?,`currentStreak` = ?,`bestStreak` = ?,`isCompletedToday` = ?,`totalCompletions` = ?,`createdAt` = ?,`lastCompletedAt` = ?,`nextDueAt` = ?,`scheduledTimes` = ?,`completedTimes` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Habit entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getDescription());
        final String _tmp = __converters.fromPeriod(entity.getPeriod());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getCurrentStreak());
        statement.bindLong(6, entity.getBestStreak());
        final int _tmp_1 = entity.isCompletedToday() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getTotalCompletions());
        statement.bindLong(9, entity.getCreatedAt());
        if (entity.getLastCompletedAt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getLastCompletedAt());
        }
        statement.bindLong(11, entity.getNextDueAt());
        final String _tmp_2 = __converters.fromStringList(entity.getScheduledTimes());
        statement.bindString(12, _tmp_2);
        final String _tmp_3 = __converters.fromStringList(entity.getCompletedTimes());
        statement.bindString(13, _tmp_3);
        statement.bindLong(14, entity.getId());
      }
    };
    this.__preparedStmtOfResetDailyCompletions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE habits SET isCompletedToday = 0, completedTimes = ''";
        return _query;
      }
    };
    this.__preparedStmtOfCompleteHabit = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE habits SET currentStreak = ?, bestStreak = ?, isCompletedToday = 1, totalCompletions = totalCompletions + 1, lastCompletedAt = ?, nextDueAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateCompletedTimes = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE habits SET completedTimes = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfResetStreak = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE habits SET currentStreak = 0 WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertHabit(final Habit habit, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfHabit.insertAndReturnId(habit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteHabit(final Habit habit, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfHabit.handle(habit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateHabit(final Habit habit, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHabit.handle(habit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object resetDailyCompletions(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetDailyCompletions.acquire();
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
          __preparedStmtOfResetDailyCompletions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object completeHabit(final long habitId, final int streak, final int bestStreak,
      final long completedAt, final long nextDueAt, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfCompleteHabit.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, streak);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, bestStreak);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, completedAt);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, nextDueAt);
        _argIndex = 5;
        _stmt.bindLong(_argIndex, habitId);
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
          __preparedStmtOfCompleteHabit.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCompletedTimes(final long habitId, final String completedTimes,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCompletedTimes.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, completedTimes);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, habitId);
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
          __preparedStmtOfUpdateCompletedTimes.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object resetStreak(final long habitId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetStreak.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, habitId);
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
          __preparedStmtOfResetStreak.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Habit>> getAllHabits() {
    final String _sql = "SELECT * FROM habits ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habits"}, new Callable<List<Habit>>() {
      @Override
      @NonNull
      public List<Habit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPeriod = CursorUtil.getColumnIndexOrThrow(_cursor, "period");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfBestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "bestStreak");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfTotalCompletions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCompletions");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLastCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedAt");
          final int _cursorIndexOfNextDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueAt");
          final int _cursorIndexOfScheduledTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimes");
          final int _cursorIndexOfCompletedTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "completedTimes");
          final List<Habit> _result = new ArrayList<Habit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Habit _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Period _tmpPeriod;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPeriod);
            _tmpPeriod = __converters.toPeriod(_tmp);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpBestStreak;
            _tmpBestStreak = _cursor.getInt(_cursorIndexOfBestStreak);
            final boolean _tmpIsCompletedToday;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_1 != 0;
            final int _tmpTotalCompletions;
            _tmpTotalCompletions = _cursor.getInt(_cursorIndexOfTotalCompletions);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastCompletedAt;
            if (_cursor.isNull(_cursorIndexOfLastCompletedAt)) {
              _tmpLastCompletedAt = null;
            } else {
              _tmpLastCompletedAt = _cursor.getLong(_cursorIndexOfLastCompletedAt);
            }
            final long _tmpNextDueAt;
            _tmpNextDueAt = _cursor.getLong(_cursorIndexOfNextDueAt);
            final List<String> _tmpScheduledTimes;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfScheduledTimes);
            _tmpScheduledTimes = __converters.toStringList(_tmp_2);
            final List<String> _tmpCompletedTimes;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfCompletedTimes);
            _tmpCompletedTimes = __converters.toStringList(_tmp_3);
            _item = new Habit(_tmpId,_tmpName,_tmpDescription,_tmpPeriod,_tmpCurrentStreak,_tmpBestStreak,_tmpIsCompletedToday,_tmpTotalCompletions,_tmpCreatedAt,_tmpLastCompletedAt,_tmpNextDueAt,_tmpScheduledTimes,_tmpCompletedTimes);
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
  public Flow<List<Habit>> getDueHabits(final long currentTime) {
    final String _sql = "SELECT * FROM habits WHERE nextDueAt <= ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, currentTime);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habits"}, new Callable<List<Habit>>() {
      @Override
      @NonNull
      public List<Habit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPeriod = CursorUtil.getColumnIndexOrThrow(_cursor, "period");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfBestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "bestStreak");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfTotalCompletions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCompletions");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLastCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedAt");
          final int _cursorIndexOfNextDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueAt");
          final int _cursorIndexOfScheduledTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimes");
          final int _cursorIndexOfCompletedTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "completedTimes");
          final List<Habit> _result = new ArrayList<Habit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Habit _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Period _tmpPeriod;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPeriod);
            _tmpPeriod = __converters.toPeriod(_tmp);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpBestStreak;
            _tmpBestStreak = _cursor.getInt(_cursorIndexOfBestStreak);
            final boolean _tmpIsCompletedToday;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_1 != 0;
            final int _tmpTotalCompletions;
            _tmpTotalCompletions = _cursor.getInt(_cursorIndexOfTotalCompletions);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastCompletedAt;
            if (_cursor.isNull(_cursorIndexOfLastCompletedAt)) {
              _tmpLastCompletedAt = null;
            } else {
              _tmpLastCompletedAt = _cursor.getLong(_cursorIndexOfLastCompletedAt);
            }
            final long _tmpNextDueAt;
            _tmpNextDueAt = _cursor.getLong(_cursorIndexOfNextDueAt);
            final List<String> _tmpScheduledTimes;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfScheduledTimes);
            _tmpScheduledTimes = __converters.toStringList(_tmp_2);
            final List<String> _tmpCompletedTimes;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfCompletedTimes);
            _tmpCompletedTimes = __converters.toStringList(_tmp_3);
            _item = new Habit(_tmpId,_tmpName,_tmpDescription,_tmpPeriod,_tmpCurrentStreak,_tmpBestStreak,_tmpIsCompletedToday,_tmpTotalCompletions,_tmpCreatedAt,_tmpLastCompletedAt,_tmpNextDueAt,_tmpScheduledTimes,_tmpCompletedTimes);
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
  public Flow<Habit> getHabitById(final long habitId) {
    final String _sql = "SELECT * FROM habits WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, habitId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habits"}, new Callable<Habit>() {
      @Override
      @Nullable
      public Habit call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPeriod = CursorUtil.getColumnIndexOrThrow(_cursor, "period");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfBestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "bestStreak");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfTotalCompletions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCompletions");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLastCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedAt");
          final int _cursorIndexOfNextDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueAt");
          final int _cursorIndexOfScheduledTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimes");
          final int _cursorIndexOfCompletedTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "completedTimes");
          final Habit _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Period _tmpPeriod;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPeriod);
            _tmpPeriod = __converters.toPeriod(_tmp);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpBestStreak;
            _tmpBestStreak = _cursor.getInt(_cursorIndexOfBestStreak);
            final boolean _tmpIsCompletedToday;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_1 != 0;
            final int _tmpTotalCompletions;
            _tmpTotalCompletions = _cursor.getInt(_cursorIndexOfTotalCompletions);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastCompletedAt;
            if (_cursor.isNull(_cursorIndexOfLastCompletedAt)) {
              _tmpLastCompletedAt = null;
            } else {
              _tmpLastCompletedAt = _cursor.getLong(_cursorIndexOfLastCompletedAt);
            }
            final long _tmpNextDueAt;
            _tmpNextDueAt = _cursor.getLong(_cursorIndexOfNextDueAt);
            final List<String> _tmpScheduledTimes;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfScheduledTimes);
            _tmpScheduledTimes = __converters.toStringList(_tmp_2);
            final List<String> _tmpCompletedTimes;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfCompletedTimes);
            _tmpCompletedTimes = __converters.toStringList(_tmp_3);
            _result = new Habit(_tmpId,_tmpName,_tmpDescription,_tmpPeriod,_tmpCurrentStreak,_tmpBestStreak,_tmpIsCompletedToday,_tmpTotalCompletions,_tmpCreatedAt,_tmpLastCompletedAt,_tmpNextDueAt,_tmpScheduledTimes,_tmpCompletedTimes);
          } else {
            _result = null;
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
  public Flow<List<Habit>> getHabitsByPeriod(final String period) {
    final String _sql = "SELECT * FROM habits WHERE period = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, period);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habits"}, new Callable<List<Habit>>() {
      @Override
      @NonNull
      public List<Habit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPeriod = CursorUtil.getColumnIndexOrThrow(_cursor, "period");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfBestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "bestStreak");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfTotalCompletions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCompletions");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLastCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedAt");
          final int _cursorIndexOfNextDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueAt");
          final int _cursorIndexOfScheduledTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimes");
          final int _cursorIndexOfCompletedTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "completedTimes");
          final List<Habit> _result = new ArrayList<Habit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Habit _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Period _tmpPeriod;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPeriod);
            _tmpPeriod = __converters.toPeriod(_tmp);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpBestStreak;
            _tmpBestStreak = _cursor.getInt(_cursorIndexOfBestStreak);
            final boolean _tmpIsCompletedToday;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_1 != 0;
            final int _tmpTotalCompletions;
            _tmpTotalCompletions = _cursor.getInt(_cursorIndexOfTotalCompletions);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastCompletedAt;
            if (_cursor.isNull(_cursorIndexOfLastCompletedAt)) {
              _tmpLastCompletedAt = null;
            } else {
              _tmpLastCompletedAt = _cursor.getLong(_cursorIndexOfLastCompletedAt);
            }
            final long _tmpNextDueAt;
            _tmpNextDueAt = _cursor.getLong(_cursorIndexOfNextDueAt);
            final List<String> _tmpScheduledTimes;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfScheduledTimes);
            _tmpScheduledTimes = __converters.toStringList(_tmp_2);
            final List<String> _tmpCompletedTimes;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfCompletedTimes);
            _tmpCompletedTimes = __converters.toStringList(_tmp_3);
            _item = new Habit(_tmpId,_tmpName,_tmpDescription,_tmpPeriod,_tmpCurrentStreak,_tmpBestStreak,_tmpIsCompletedToday,_tmpTotalCompletions,_tmpCreatedAt,_tmpLastCompletedAt,_tmpNextDueAt,_tmpScheduledTimes,_tmpCompletedTimes);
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
  public Flow<List<Habit>> getCompletedTodayHabits() {
    final String _sql = "SELECT * FROM habits WHERE isCompletedToday = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habits"}, new Callable<List<Habit>>() {
      @Override
      @NonNull
      public List<Habit> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfPeriod = CursorUtil.getColumnIndexOrThrow(_cursor, "period");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfBestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "bestStreak");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfTotalCompletions = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCompletions");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfLastCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedAt");
          final int _cursorIndexOfNextDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueAt");
          final int _cursorIndexOfScheduledTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimes");
          final int _cursorIndexOfCompletedTimes = CursorUtil.getColumnIndexOrThrow(_cursor, "completedTimes");
          final List<Habit> _result = new ArrayList<Habit>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Habit _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final Period _tmpPeriod;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfPeriod);
            _tmpPeriod = __converters.toPeriod(_tmp);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpBestStreak;
            _tmpBestStreak = _cursor.getInt(_cursorIndexOfBestStreak);
            final boolean _tmpIsCompletedToday;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_1 != 0;
            final int _tmpTotalCompletions;
            _tmpTotalCompletions = _cursor.getInt(_cursorIndexOfTotalCompletions);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastCompletedAt;
            if (_cursor.isNull(_cursorIndexOfLastCompletedAt)) {
              _tmpLastCompletedAt = null;
            } else {
              _tmpLastCompletedAt = _cursor.getLong(_cursorIndexOfLastCompletedAt);
            }
            final long _tmpNextDueAt;
            _tmpNextDueAt = _cursor.getLong(_cursorIndexOfNextDueAt);
            final List<String> _tmpScheduledTimes;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfScheduledTimes);
            _tmpScheduledTimes = __converters.toStringList(_tmp_2);
            final List<String> _tmpCompletedTimes;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfCompletedTimes);
            _tmpCompletedTimes = __converters.toStringList(_tmp_3);
            _item = new Habit(_tmpId,_tmpName,_tmpDescription,_tmpPeriod,_tmpCurrentStreak,_tmpBestStreak,_tmpIsCompletedToday,_tmpTotalCompletions,_tmpCreatedAt,_tmpLastCompletedAt,_tmpNextDueAt,_tmpScheduledTimes,_tmpCompletedTimes);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
