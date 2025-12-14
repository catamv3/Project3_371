package com.example.project3.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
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
import com.example.project3.data.entities.GameProgress;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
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
public final class GameProgressDao_Impl implements GameProgressDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<GameProgress> __insertionAdapterOfGameProgress;

  private final EntityDeletionOrUpdateAdapter<GameProgress> __deletionAdapterOfGameProgress;

  private final EntityDeletionOrUpdateAdapter<GameProgress> __updateAdapterOfGameProgress;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllProgressForKid;

  public GameProgressDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfGameProgress = new EntityInsertionAdapter<GameProgress>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `game_progress` (`id`,`kidId`,`level`,`gameNumber`,`score`,`completed`,`attempts`,`timestamp`,`commandsUsed`,`timeSpentSeconds`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final GameProgress entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getKidId());
        statement.bindLong(3, entity.getLevel());
        statement.bindLong(4, entity.getGameNumber());
        statement.bindLong(5, entity.getScore());
        final int _tmp = entity.getCompleted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getAttempts());
        statement.bindLong(8, entity.getTimestamp());
        statement.bindLong(9, entity.getCommandsUsed());
        statement.bindLong(10, entity.getTimeSpentSeconds());
      }
    };
    this.__deletionAdapterOfGameProgress = new EntityDeletionOrUpdateAdapter<GameProgress>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `game_progress` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final GameProgress entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfGameProgress = new EntityDeletionOrUpdateAdapter<GameProgress>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `game_progress` SET `id` = ?,`kidId` = ?,`level` = ?,`gameNumber` = ?,`score` = ?,`completed` = ?,`attempts` = ?,`timestamp` = ?,`commandsUsed` = ?,`timeSpentSeconds` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final GameProgress entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getKidId());
        statement.bindLong(3, entity.getLevel());
        statement.bindLong(4, entity.getGameNumber());
        statement.bindLong(5, entity.getScore());
        final int _tmp = entity.getCompleted() ? 1 : 0;
        statement.bindLong(6, _tmp);
        statement.bindLong(7, entity.getAttempts());
        statement.bindLong(8, entity.getTimestamp());
        statement.bindLong(9, entity.getCommandsUsed());
        statement.bindLong(10, entity.getTimeSpentSeconds());
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAllProgressForKid = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM game_progress WHERE kidId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final GameProgress gameProgress,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfGameProgress.insertAndReturnId(gameProgress);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final GameProgress gameProgress,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfGameProgress.handle(gameProgress);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final GameProgress gameProgress,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfGameProgress.handle(gameProgress);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllProgressForKid(final int kidId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllProgressForKid.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, kidId);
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
          __preparedStmtOfDeleteAllProgressForKid.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getProgressByKidId(final int kidId,
      final Continuation<? super List<GameProgress>> $completion) {
    final String _sql = "SELECT * FROM game_progress WHERE kidId = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
            _result.add(_item);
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
  public Flow<List<GameProgress>> getProgressByKidIdFlow(final int kidId) {
    final String _sql = "SELECT * FROM game_progress WHERE kidId = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"game_progress"}, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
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
  public Object getProgressByLevelAndGame(final int kidId, final int level, final int gameNumber,
      final Continuation<? super List<GameProgress>> $completion) {
    final String _sql = "SELECT * FROM game_progress WHERE kidId = ? AND level = ? AND gameNumber = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, level);
    _argIndex = 3;
    _statement.bindLong(_argIndex, gameNumber);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
            _result.add(_item);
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
  public Object getCompletedGames(final int kidId,
      final Continuation<? super List<GameProgress>> $completion) {
    final String _sql = "SELECT * FROM game_progress WHERE kidId = ? AND completed = 1 ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
            _result.add(_item);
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
  public Object getBestScore(final int kidId, final int level, final int gameNumber,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT MAX(score) FROM game_progress WHERE kidId = ? AND level = ? AND gameNumber = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, level);
    _argIndex = 3;
    _statement.bindLong(_argIndex, gameNumber);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object getTotalCompletedGames(final int kidId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM game_progress WHERE kidId = ? AND completed = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object getTotalAttempts(final int kidId, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT SUM(attempts) FROM game_progress WHERE kidId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @Nullable
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object getAverageScore(final int kidId, final Continuation<? super Double> $completion) {
    final String _sql = "SELECT AVG(score) FROM game_progress WHERE kidId = ? AND completed = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object getRecentSessions(final int kidId,
      final Continuation<? super List<GameProgress>> $completion) {
    final String _sql = "SELECT * FROM game_progress WHERE kidId = ? ORDER BY timestamp DESC LIMIT 10";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, kidId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
            _result.add(_item);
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
  public Object getProgressForParent(final int parentId,
      final Continuation<? super List<GameProgress>> $completion) {
    final String _sql = "\n"
            + "        SELECT gp.* FROM game_progress gp\n"
            + "        INNER JOIN users u ON gp.kidId = u.id\n"
            + "        WHERE u.parentId = ?\n"
            + "        ORDER BY gp.timestamp DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, parentId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<GameProgress>>() {
      @Override
      @NonNull
      public List<GameProgress> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfKidId = CursorUtil.getColumnIndexOrThrow(_cursor, "kidId");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfGameNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "gameNumber");
          final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfCommandsUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "commandsUsed");
          final int _cursorIndexOfTimeSpentSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "timeSpentSeconds");
          final List<GameProgress> _result = new ArrayList<GameProgress>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final GameProgress _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpKidId;
            _tmpKidId = _cursor.getInt(_cursorIndexOfKidId);
            final int _tmpLevel;
            _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
            final int _tmpGameNumber;
            _tmpGameNumber = _cursor.getInt(_cursorIndexOfGameNumber);
            final int _tmpScore;
            _tmpScore = _cursor.getInt(_cursorIndexOfScore);
            final boolean _tmpCompleted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpCommandsUsed;
            _tmpCommandsUsed = _cursor.getInt(_cursorIndexOfCommandsUsed);
            final int _tmpTimeSpentSeconds;
            _tmpTimeSpentSeconds = _cursor.getInt(_cursorIndexOfTimeSpentSeconds);
            _item = new GameProgress(_tmpId,_tmpKidId,_tmpLevel,_tmpGameNumber,_tmpScore,_tmpCompleted,_tmpAttempts,_tmpTimestamp,_tmpCommandsUsed,_tmpTimeSpentSeconds);
            _result.add(_item);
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
