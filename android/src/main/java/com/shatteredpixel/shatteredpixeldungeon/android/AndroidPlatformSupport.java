/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.UriPermission;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Rect;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;
import android.view.DisplayCutout;
import android.view.RoundedCorner;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidEventListener;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.PixmapPacker;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import com.watabou.utils.ThaiTextUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AndroidPlatformSupport extends PlatformSupport {

	private volatile WindowInsets cachedRootInsets = null;
	private final int[] lastInsetSignature = new int[]{-1, -1, -1, -1};

	private WindowInsets getRootInsetsSafe() {
		if (cachedRootInsets != null) {
			return cachedRootInsets;
		}
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
				&& AndroidLauncher.instance != null
				&& AndroidLauncher.instance.getApplicationWindow() != null
				&& AndroidLauncher.instance.getApplicationWindow().getDecorView() != null) {
			return AndroidLauncher.instance.getApplicationWindow().getDecorView().getRootWindowInsets();
		}
		return null;
	}

	public void onWindowInsetsApplied(WindowInsets insets) {
		if (insets == null) return;
		cachedRootInsets = insets;
		RectF safe = getSafeInsets(INSET_ALL);
		int l = Math.round(safe.left);
		int t = Math.round(safe.top);
		int r = Math.round(safe.right);
		int b = Math.round(safe.bottom);

		boolean firstTime = lastInsetSignature[0] == -1;
		boolean changed = firstTime
				? (l > 0 || t > 0 || r > 0 || b > 0)
				: (l != lastInsetSignature[0] || t != lastInsetSignature[1]
				   || r != lastInsetSignature[2] || b != lastInsetSignature[3]);

		lastInsetSignature[0] = l;
		lastInsetSignature[1] = t;
		lastInsetSignature[2] = r;
		lastInsetSignature[3] = b;

		if (changed && Game.scene() != null) {
			Game.runOnRenderThread(new com.watabou.utils.Callback() {
				@Override
				public void call() {
					ShatteredPixelDungeon.seamlessResetScene();
				}
			});
		}
	}
	
	public void updateDisplaySize(){
		AndroidLauncher.instance.setRequestedOrientation( SPDSettings.landscape() ?
				ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE :
				ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED );

		ShatteredPixelDungeon.seamlessResetScene();
	}

	public boolean supportsFullScreen(){
		//We support hiding the navigation bar or gesture bar, if it is present
		// on Android 9+ we check for this, on earlier just assume it's present
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			WindowInsets insets = getRootInsetsSafe();
			if (insets == null) return true;
			android.graphics.Insets nav = insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars());
			return nav.bottom > 0 || nav.right > 0 || nav.left > 0;
		} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			WindowInsets insets = getRootInsetsSafe();
			return insets != null && (insets.getStableInsetBottom() > 0 || insets.getStableInsetRight() > 0 || insets.getStableInsetLeft() > 0);
		} else {
			return true;
		}
	}

	@Override
	public RectF getDisplayCutout() {
		RectF cutoutRect = new RectF();

		//some extra logic here is because cutouts can apparently be returned inverted
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			WindowInsets rootInsets = getRootInsetsSafe();
			DisplayCutout cutout = rootInsets != null ? rootInsets.getDisplayCutout() : null;

			Rect largest = null;
			if (cutout != null) {
				for (Rect r : cutout.getBoundingRects()) {
					if (largest == null
							|| Math.abs(r.height() * r.width()) > Math.abs(largest.height() * largest.width())) {
						largest = r;
					}
				}
			}

			if (largest != null){
				cutoutRect.left = Math.min(largest.left, largest.right);
				cutoutRect.right = Math.max(largest.left, largest.right);
				cutoutRect.top  = Math.min(largest.top, largest.bottom);
				cutoutRect.bottom  = Math.max(largest.top, largest.bottom);
			}
		}

		return cutoutRect;
	}

	@Override
	public RectF getSafeInsets( int level ) {
		RectF insets = new RectF();

		//getting insets technically works down to 6.0 Marshmallow, but we let the device handle all of that prior to 9.0 Pie
		try {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
				&& AndroidLauncher.instance != null
				&& !AndroidLauncher.instance.isInMultiWindowMode()) {
			WindowInsets rootInsets = getRootInsetsSafe();
			if (rootInsets != null) {
				boolean mobile = SPDSettings.mobileMode();

				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
					// Android 11–16 modern WindowInsets API (properly handles edge-to-edge!)
					android.graphics.Insets cutoutIns = rootInsets.getInsets(WindowInsets.Type.displayCutout());
					android.graphics.Insets sysBars = rootInsets.getInsets(WindowInsets.Type.systemBars());
					android.graphics.Insets navBars = rootInsets.getInsets(WindowInsets.Type.navigationBars());

					// Respect navigation bar when visible or in Mobile Mode
					if (!SPDSettings.fullscreen() || mobile) {
						insets.left = Math.max(insets.left, navBars.left);
						insets.right = Math.max(insets.right, navBars.right);
						insets.bottom = Math.max(insets.bottom, navBars.bottom);
					}
					if (!SPDSettings.fullscreen()) {
						insets.top = Math.max(insets.top, sysBars.top);
					} else if (mobile) {
						// Even in fullscreen, respect status bar if the OS keeps it visible (e.g. edge-to-edge)
						insets.top = Math.max(insets.top, sysBars.top);

						// On gesture-navigation phones (modern 19.5:9 / 20:9 / 21:9 devices),
						// keep bottom HUD/Quickslots cleanly above the gesture home pill even in immersive mode,
						// while not wasting 48dp when a 3-button nav bar is explicitly hidden.
						float density = AndroidLauncher.instance.getResources().getDisplayMetrics().density;
						android.graphics.Insets navStable = rootInsets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars());
						android.graphics.Insets mandGestures = rootInsets.getInsets(WindowInsets.Type.mandatorySystemGestures());
						int gestureThreshold = Math.round(36f * density);
						int maxGesturePad = Math.round(28f * density);
						if (navStable.bottom > 0 && navStable.bottom <= gestureThreshold) {
							insets.bottom = Math.max(insets.bottom, Math.max(navStable.bottom, Math.min(mandGestures.bottom, maxGesturePad)));
						}
					}

					// Always protect against display cutouts (notch / punch-hole / Dynamic Island) in Mobile Mode or higher inset levels
					if (mobile || level > INSET_BLK) {
						insets.left = Math.max(insets.left, cutoutIns.left);
						insets.top = Math.max(insets.top, cutoutIns.top);
						insets.right = Math.max(insets.right, cutoutIns.right);
						insets.bottom = Math.max(insets.bottom, cutoutIns.bottom);
					}

					// Protect against strongly curved / rounded display corners on Android 12+ (API 31+)
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && (mobile || level == INSET_ALL)) {
						RoundedCorner tl = rootInsets.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT);
						RoundedCorner tr = rootInsets.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT);
						RoundedCorner bl = rootInsets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT);
						RoundedCorner br = rootInsets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT);
						int rTL = tl != null ? tl.getRadius() : 0;
						int rTR = tr != null ? tr.getRadius() : 0;
						int rBL = bl != null ? bl.getRadius() : 0;
						int rBR = br != null ? br.getRadius() : 0;

						if (Game.height >= Game.width) {
							// Portrait: avoid clipping top-left/top-right HUD and bottom toolbar corners
							insets.top = Math.max(insets.top, Math.round(Math.max(rTL, rTR) * 0.25f));
							insets.bottom = Math.max(insets.bottom, Math.round(Math.max(rBL, rBR) * 0.28f));
						} else {
							// Landscape: protect left & right curved corners instead of wasting vertical height
							insets.left = Math.max(insets.left, Math.round(Math.max(rTL, rBL) * 0.25f));
							insets.right = Math.max(insets.right, Math.round(Math.max(rTR, rBR) * 0.25f));
						}
					}
				} else {
					// Android 9–10 fallback
					if ((supportsFullScreen() && !SPDSettings.fullscreen()) || mobile) {
						insets.left = Math.max(insets.left, rootInsets.getStableInsetLeft());
						insets.right = Math.max(insets.right, rootInsets.getStableInsetRight());
						insets.bottom = Math.max(insets.bottom, rootInsets.getStableInsetBottom());
					}

					if (mobile || level > INSET_BLK) {
						DisplayCutout cutout = rootInsets.getDisplayCutout();

						if (cutout != null) {
							boolean largeCutout = mobile;
							boolean cutoutsPresent = false;

							int screenSize = Game.width * Game.height;
							for (Rect r : cutout.getBoundingRects()) {
								int cutoutSize = Math.abs(r.height() * r.width());
								if (cutoutSize > 0){
									cutoutsPresent = true;
									if (cutoutSize * 133.33f >= screenSize) {
										largeCutout = true;
									}
								}
							}

							if (!cutoutsPresent){
								largeCutout = true;
							}

							if (largeCutout || level == INSET_ALL) {
								insets.left = Math.max(insets.left, cutout.getSafeInsetLeft());
								insets.top = Math.max(insets.top, cutout.getSafeInsetTop());
								insets.right = Math.max(insets.right, cutout.getSafeInsetRight());
								insets.bottom = Math.max(insets.bottom, cutout.getSafeInsetBottom());
							}
						}
					}
				}
			}
		}
		} catch (Exception ignored) {
		}
		return insets;
	}

	public void updateSystemUI() {
		if (AndroidLauncher.instance == null) return;
		AndroidLauncher.instance.runOnUiThread(new Runnable() {
			@Override
			public void run() {
				try {
				boolean fullscreen = Build.VERSION.SDK_INT < Build.VERSION_CODES.N
						|| !AndroidLauncher.instance.isInMultiWindowMode();

				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AndroidLauncher.instance.getWindow() != null) {
					AndroidLauncher.instance.getWindow().setStatusBarColor(Color.TRANSPARENT);
					AndroidLauncher.instance.getWindow().setNavigationBarColor(Color.TRANSPARENT);
					AndroidLauncher.instance.getWindow().setStatusBarContrastEnforced(false);
					AndroidLauncher.instance.getWindow().setNavigationBarContrastEnforced(false);
				}

				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
					if (AndroidLauncher.instance.getWindow() != null) {
						AndroidLauncher.instance.getWindow().setDecorFitsSystemWindows(false);
						WindowInsetsController controller = AndroidLauncher.instance.getWindow().getInsetsController();
						if (controller != null) {
							if (fullscreen && SPDSettings.fullscreen()) {
								controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
								controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
							} else if (fullscreen) {
								controller.hide(WindowInsets.Type.statusBars());
								controller.show(WindowInsets.Type.navigationBars());
								controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
							} else {
								controller.show(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
							}
						}
					}
					return;
				}
				
				if (fullscreen){
					AndroidLauncher.instance.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
							WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
				} else {
					AndroidLauncher.instance.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN,
							WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
				}

				if (supportsFullScreen() && SPDSettings.fullscreen()) {
					AndroidLauncher.instance.getWindow().getDecorView().setSystemUiVisibility(
							View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
									| View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
									| View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY );
				} else {
					//still want to hide the status bar and cutout void
					AndroidLauncher.instance.getWindow().getDecorView().setSystemUiVisibility(
							View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN );
				}
				} catch (Exception ignored) {
				}
			}
		});
		
	}
	
	@Override
	public boolean connectedToUnmeteredNetwork() {
		//Returns true if using unmetered connection
		return !((ConnectivityManager) AndroidLauncher.instance.getSystemService(Context.CONNECTIVITY_SERVICE)).isActiveNetworkMetered();
	}

	@Override
	public boolean supportsVibration() {
		return true; //always true on Android
	}

	@Override
	//Note that this returns the URI string, not just the folder name!
	public String getExternalDataFolder(String folderName) {
		//accepts either a folder name or a full URI
		String URIString = null;
		if (folderName != null && folderName.startsWith("content://")){
			URIString = folderName;
		}

		ContentResolver resolver = ((AndroidApplication)Gdx.app).getContentResolver();
		List<UriPermission> Uris = resolver.getPersistedUriPermissions();

		Uri folderURI = null;
		for (UriPermission p : Uris){
			if (p.isReadPermission() && p.isWritePermission()){
				if (URIString != null){
					if (URIString.equals(p.getUri().toString())){
						folderURI = p.getUri();
					}
				} else if (folderName != null && !folderName.isEmpty()){
					String name = p.getUri().getLastPathSegment();
					name = name.substring(name.indexOf(':')+1);
					if (name.equalsIgnoreCase(folderName)) {
						folderURI = p.getUri();
					}
				} else {
					folderURI = p.getUri();
				}
			}
		}

		if (folderURI != null){

			//check if this folder we have permission for actually exists
			Uri documentList = DocumentsContract.buildChildDocumentsUriUsingTree(folderURI, DocumentsContract.getTreeDocumentId(folderURI));
			Cursor cursor = resolver.query(documentList, null, null, null, null);
			//clear our URI permission if folder was deleted and try again
			if (cursor == null){
				resolver.releasePersistableUriPermission(folderURI, Intent.FLAG_GRANT_READ_URI_PERMISSION
						| Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
				return getExternalDataFolder(folderName);
			}

			return folderURI.toString();
		} else {
			return null;
		}
	}

	private static AndroidEventListener listener;
	private static final int FOLDER_CODE = 1234;

	@Override
	public void createExternalDataFolder(String folderName, FolderCreationCallback callback) {
		Intent intent;
		intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);

		//just a suggestion, only works if the folder already exists =S
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, folderName);
		}

		//handling the result of the intent
		if (listener == null){
			listener = new AndroidEventListener() {
				@Override
				public void onActivityResult(int requestCode, int resultCode, Intent data) {
					if (requestCode == FOLDER_CODE){
						if (resultCode == Activity.RESULT_OK && data != null){
							Uri uri = data.getData();

							//this lets us retain permissions until user changes the folder or app is uninstalled
							((AndroidApplication)Gdx.app).getContentResolver().takePersistableUriPermission(uri,
									(Intent.FLAG_GRANT_READ_URI_PERMISSION
											| Intent.FLAG_GRANT_WRITE_URI_PERMISSION));

							callback.call(uri.toString());

						} else {
							callback.call(null);
						}
					}
				}
			};
			((AndroidApplication)Gdx.app).addAndroidEventListener(listener);
		}

		//we launch the activity flow here, which shows a folder creator/selector UI to the user.
		((AndroidApplication)Gdx.app).startActivityForResult(intent, FOLDER_CODE);
	}

	private Uri getExternalDataFile(String foldername, String filename, boolean create) {
		Uri folder = Uri.parse(getExternalDataFolder(foldername));
		ContentResolver resolver = ((AndroidApplication)Gdx.app).getContentResolver();

		try {

			//if file already exists, return its Uri
			Uri documentList = DocumentsContract.buildChildDocumentsUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
			Cursor cursor = resolver.query(documentList, null, null, null, null);
			if (cursor != null){
				int displayIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME);
				int IDIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID);
				while (cursor.moveToNext()){
					if (filename.equals(cursor.getString(displayIdx))){
						return DocumentsContract.buildDocumentUriUsingTree(folder, cursor.getString(IDIdx));
					}
				}
			}

			if (!create){
				return null;
			}

			//otherwise, create the file
			folder = DocumentsContract.buildDocumentUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder));
			Uri document = DocumentsContract.createDocument(resolver, folder, "application/octet-stream", filename);
			return document;
		} catch (Exception e) {
			return null;
		}

	}

	@Override
	public InputStream readExternalDataFile(String folderName, String fileName) {
		Uri file = getExternalDataFile(folderName, fileName, false);
		if (file == null){
			return null;
		}
		ContentResolver resolver = ((AndroidApplication)Gdx.app).getContentResolver();
		try {
			return resolver.openInputStream(file);
		} catch (Exception e) {
			return null;
		}
	}

	@Override
	public OutputStream writeExternalDataFile(String folderName, String fileName) {
		Uri file = getExternalDataFile(folderName, fileName, true);
		ContentResolver resolver = ((AndroidApplication)Gdx.app).getContentResolver();
		try {
			//always overwrites, just calling this deletes file contents!
			return resolver.openOutputStream(file, "wt");
		} catch (Exception e) {
			return null;
		}
	}

	/* FONT SUPPORT */
	
	//droid sans / roboto, or a custom pixel font, for use with Latin and Cyrillic languages
	private static FreeTypeFontGenerator basicFontGenerator;
	//droid sans / nanum gothic / noto sans, for use with Korean
	private static FreeTypeFontGenerator KRFontGenerator;
	//droid sans / noto sans, for use with Chinese
	private static FreeTypeFontGenerator ZHFontGenerator;
	//droid sans / noto sans, for use with Japanese
	private static FreeTypeFontGenerator JPFontGenerator;
	//droid sans / noto sans, for use with Arabic
	private static FreeTypeFontGenerator ARFontGenerator;
	//Sarabun Thai + Latin font for use with Thai
	private static FreeTypeFontGenerator THFontGenerator;

	//special logic for handling korean android 6.0 font oddities
	private static boolean koreanAndroid6OTF = false;
	
	@Override
	public void setupFontGenerators(int pageSize, boolean systemfont) {
		//don't bother doing anything if nothing has changed
		if (fonts != null && this.pageSize == pageSize && this.systemfont == systemfont){
			return;
		}
		this.pageSize = pageSize;
		this.systemfont = systemfont;

		resetGenerators(false);
		fonts = new HashMap<>();
		basicFontGenerator = KRFontGenerator = ZHFontGenerator = JPFontGenerator = ARFontGenerator = THFontGenerator = null;
		
		if (systemfont && Gdx.files.absolute("/system/fonts/Roboto-Regular.ttf").exists()) {
			basicFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/Roboto-Regular.ttf"));
		} else if (systemfont && Gdx.files.absolute("/system/fonts/DroidSans.ttf").exists()){
			basicFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/DroidSans.ttf"));
		} else {
			basicFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel_font.ttf"));
		}
		
		//android 7.0+. all asian fonts are nicely contained in one spot
		if (Gdx.files.absolute("/system/fonts/NotoSansCJK-Regular.ttc").exists()) {
			//typefaces are 0-JP, 1-KR, 2-SC, 3-TC.
			int typeFace;
			switch (SPDSettings.language()) {
				case JAPANESE:
					typeFace = 0;
					break;
				case KOREAN:
					typeFace = 1;
					break;
				case CHI_SMPL:
				default:
					typeFace = 2;
					break;
				case CHI_TRAD:
					typeFace = 3;
					break;
			}
			KRFontGenerator = ZHFontGenerator = JPFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NotoSansCJK-Regular.ttc"), typeFace);
			
		//otherwise we have to go over a few possibilities.
		} else {
			
			//Korean font generators
			if (Gdx.files.absolute("/system/fonts/NanumGothic.ttf").exists()){
				KRFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NanumGothic.ttf"));
			} else if (Gdx.files.absolute("/system/fonts/NotoSansKR-Regular.otf").exists()){
				KRFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NotoSansKR-Regular.otf"));
				koreanAndroid6OTF = true;
			}
			
			//Chinese font generators
			//we don't use a separate generator for traditional chinese because
			// NotoSansTC-Regular and NotoSansHant-Regular seem to only contain some hant-specific
			// ways to draw certain symbols, too much messing for old android
			if (Gdx.files.absolute("/system/fonts/NotoSansSC-Regular.otf").exists()){
				ZHFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NotoSansSC-Regular.otf"));
			} else if (Gdx.files.absolute("/system/fonts/NotoSansHans-Regular.otf").exists()){
				ZHFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NotoSansHans-Regular.otf"));
			}
			
			//Japaneses font generators
			if (Gdx.files.absolute("/system/fonts/NotoSansJP-Regular.otf").exists()){
				JPFontGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/NotoSansJP-Regular.otf"));
			}
			
			//set up a fallback generator for any remaining fonts
			FreeTypeFontGenerator fallbackGenerator;
			if (Gdx.files.absolute("/system/fonts/DroidSansFallback.ttf").exists()){
				fallbackGenerator = new FreeTypeFontGenerator(Gdx.files.absolute("/system/fonts/DroidSansFallback.ttf"));
			} else {
				//no fallback font, just set to null =/
				fallbackGenerator = null;
			}
			
			if (KRFontGenerator == null) KRFontGenerator = fallbackGenerator;
			if (ZHFontGenerator == null) ZHFontGenerator = fallbackGenerator;
			if (JPFontGenerator == null) JPFontGenerator = fallbackGenerator;
			
		}

		//Arabic font generator
		//The built-in Arabic font files don't include a bunch of English punctuation that we need.
		//This only ends up being about 100kb, so we just bundle a custom mix here of NotoNaskhArabic and DroidSans
		ARFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/arabic_plus_english.ttf"));
		THFontGenerator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/thai_font.ttf"));

		if (basicFontGenerator != null) fonts.put(basicFontGenerator, new HashMap<>());
		if (KRFontGenerator != null) fonts.put(KRFontGenerator, new HashMap<>());
		if (ZHFontGenerator != null) fonts.put(ZHFontGenerator, new HashMap<>());
		if (JPFontGenerator != null) fonts.put(JPFontGenerator, new HashMap<>());
		if (ARFontGenerator != null) fonts.put(ARFontGenerator, new HashMap<>());
		if (THFontGenerator != null) fonts.put(THFontGenerator, new HashMap<>());
		
		//would be nice to use RGBA4444 to save memory, but this causes problems on some gpus =S
		packer = new PixmapPacker(pageSize, pageSize, Pixmap.Format.RGBA8888, 1, false);
	}

	private static Matcher KRMatcher = Pattern.compile("\\p{InHangul_Syllables}").matcher("");
	private static Matcher ZHMatcher = Pattern.compile("\\p{InCJK_Unified_Ideographs}|\\p{InCJK_Symbols_and_Punctuation}|\\p{InHalfwidth_and_Fullwidth_Forms}").matcher("");
	private static Matcher JPMatcher = Pattern.compile("\\p{InHiragana}|\\p{InKatakana}").matcher("");
	private static Matcher ARMatcher = Pattern.compile("\\p{InArabic}|\\p{InARABIC_PRESENTATION_FORMS_B}").matcher("");
	private static Matcher THMatcher = Pattern.compile("\\p{InThai}").matcher("");

	@Override
	protected FreeTypeFontGenerator getGeneratorForString( String input ){
		if (THMatcher.reset(input).find()){
			return THFontGenerator;
		} else if (KRMatcher.reset(input).find()){
			return KRFontGenerator;
		} else if (ZHMatcher.reset(input).find()){
			return ZHFontGenerator;
		} else if (JPMatcher.reset(input).find()){
			return JPFontGenerator;
		} else if (ARMatcher.reset(input).find()){
			return ARFontGenerator;
		} else if (SPDSettings.language() == Languages.THAI && THFontGenerator != null){
			return THFontGenerator;
		} else {
			return basicFontGenerator;
		}
	}

	//splits on:
	// newline for layout
	// chinese/japanese for font choice
	// '('/')' for font choice and layout in Arabic
	// '_'/'**' for highlighting
	private Pattern regularsplitter = Pattern.compile(
			"(?<=\n)|(?=\n)|(?<=_)|(?=_)|(?<=\\*\\*)|(?=\\*\\*)|" +
					"(?<=\\))|(?=\\))|(?<=\\()|(?=\\()|"+
					"(?<=\\p{InHiragana})|(?=\\p{InHiragana})|" +
					"(?<=\\p{InKatakana})|(?=\\p{InKatakana})|" +
					"(?<=\\p{InCJK_Unified_Ideographs})|(?=\\p{InCJK_Unified_Ideographs})|" +
					"(?<=\\p{InCJK_Symbols_and_Punctuation})|(?=\\p{InCJK_Symbols_and_Punctuation})|" +
					"(?<=\\p{InHalfwidth_and_Fullwidth_Forms})|(?=\\p{InHalfwidth_and_Fullwidth_Forms})");

	//additionally splits on spaces, so that each word can be laid out individually
	private Pattern regularsplitterMultiline = Pattern.compile(
			"(?<= )|(?= )|(?<=\n)|(?=\n)|(?<=_)|(?=_)|(?<=\\*\\*)|(?=\\*\\*)|" +
					"(?<=\\))|(?=\\))|(?<=\\()|(?=\\()|"+
					"(?<=\\p{InHiragana})|(?=\\p{InHiragana})|" +
					"(?<=\\p{InKatakana})|(?=\\p{InKatakana})|" +
					"(?<=\\p{InCJK_Unified_Ideographs})|(?=\\p{InCJK_Unified_Ideographs})|" +
					"(?<=\\p{InCJK_Symbols_and_Punctuation})|(?=\\p{InCJK_Symbols_and_Punctuation})|" +
					"(?<=\\p{InHalfwidth_and_Fullwidth_Forms})|(?=\\p{InHalfwidth_and_Fullwidth_Forms})");
	
	//splits on each non-hangul character. Needed for weird android 6.0 font files
	private Pattern android6KRSplitter = Pattern.compile(
			"(?<= )|(?= )|(?<=\n)|(?=\n)|(?<=_)|(?=_)|(?<=\\*\\*)|(?=\\*\\*)|" +
					"(?!\\p{InHangul_Syllables})|(?<!\\p{InHangul_Syllables})");

	@Override
	public String[] splitforTextBlock(String text, boolean multiline) {
		if (koreanAndroid6OTF && getGeneratorForString(text) == KRFontGenerator){
			return android6KRSplitter.split(text);
		} else if (multiline) {
			String[] tokens = regularsplitterMultiline.split(text);
			return ThaiTextUtils.containsThai(text) ? ThaiTextUtils.splitThaiTokens(tokens) : tokens;
		} else {
			return regularsplitter.split(text);
		}
	}
	
}
