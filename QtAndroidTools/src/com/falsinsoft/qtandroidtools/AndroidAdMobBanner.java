/*
 *	MIT License
 *
 *	Copyright (c) 2018 Fabio Falsini <falsinsoft@gmail.com>
 *
 *	Permission is hereby granted, free of charge, to any person obtaining a copy
 *	of this software and associated documentation files (the "Software"), to deal
 *	in the Software without restriction, including without limitation the rights
 *	to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *	copies of the Software, and to permit persons to whom the Software is
 *	furnished to do so, subject to the following conditions:
 *
 *	The above copyright notice and this permission notice shall be included in all
 *	copies or substantial portions of the Software.
 *
 *	THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *	IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *	FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *	AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *	LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *	OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *	SOFTWARE.
 */

package com.falsinsoft.qtandroidtools;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.LoadAdError;
import androidx.annotation.NonNull;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;
import android.widget.FrameLayout;
import android.graphics.Color;
import android.util.DisplayMetrics;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.view.WindowMetrics;
import android.graphics.Insets;
import android.view.WindowInsets;

public class AndroidAdMobBanner extends AndroidAdMob
{
    private final Activity mActivityInstance;
    private final ViewGroup mViewGroup;
    private final BannerListener mBannerListener;
    private final float mScreenDensity;

    private AdView mBannerView = null;
    private boolean mBannerLoaded = false;
    private BannerSize mBannerPixelsSize = new BannerSize();
    private int mInlineAdaptiveBannerMaxHeight = 0;
    private String[] mKeywordsList = null;

    public AndroidAdMobBanner(Context context)
    {
        super(context);
        mActivityInstance = (Activity)context;
        mBannerListener = new BannerListener();
        mScreenDensity = mActivityInstance.getResources().getDisplayMetrics().density;
        mViewGroup = (ViewGroup)mActivityInstance.getWindow().getDecorView().findViewById(android.R.id.content);
    }

    public boolean isBannerLoaded()
    {
        return mBannerLoaded;
    }

    public BannerSize getPixelsSize()
    {
        return mBannerPixelsSize;
    }

    public void setInlineAdaptiveBannerMaxHeight(int maxHeight)
    {
        mInlineAdaptiveBannerMaxHeight = (int)(((float)maxHeight) / mScreenDensity);
    }

    public void setKeywords(String[] keywordsList)
    {
        mKeywordsList = keywordsList;
    }

    public void setType(final int type)
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                AdSize bannerSize = AdSize.BANNER;

                switch(type)
                {
                    case TYPE_BANNER:
                        bannerSize = AdSize.BANNER;
                        break;
                    case TYPE_FULL_BANNER:
                        bannerSize = AdSize.FULL_BANNER;
                        break;
                    case TYPE_LARGE_BANNER:
                        bannerSize = AdSize.LARGE_BANNER;
                        break;
                    case TYPE_MEDIUM_RECTANGLE:
                        bannerSize = AdSize.MEDIUM_RECTANGLE;
                        break;
                    case TYPE_WIDE_SKYSCRAPER:
                        bannerSize = AdSize.WIDE_SKYSCRAPER;
                        break;
                    case TYPE_LEADERBOARD:
                        bannerSize = AdSize.LEADERBOARD;
                        break;
                    case TYPE_INLINE_ADAPTIVE_BANNER:
                        if(mInlineAdaptiveBannerMaxHeight == 0) return;
                        bannerSize = AdSize.getInlineAdaptiveBannerAdSize(getDisplayPixelWidth(), mInlineAdaptiveBannerMaxHeight);
                        break;
                    case TYPE_LANDSCAPE_INLINE_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getLandscapeInlineAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    case TYPE_PORTRAIT_INLINE_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getPortraitInlineAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    case TYPE_CURRENT_ORIENTATION_INLINE_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    case TYPE_LARGE_ANCHORED_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getLargeAnchoredAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    case TYPE_LARGE_LANDSCAPE_ANCHORED_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getLargeLandscapeAnchoredAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    case TYPE_LARGE_PORTRAIT_ANCHORED_ADAPTIVE_BANNER:
                        bannerSize = AdSize.getLargePortraitAnchoredAdaptiveBannerAdSize(mActivityInstance, getDisplayPixelWidth());
                        break;
                    default:
                        return;
                }
                mBannerView.setAdSize(bannerSize);

                mBannerPixelsSize.width  = (int)(((float)bannerSize.getWidthInPixels(mActivityInstance)) / mScreenDensity);
                mBannerPixelsSize.height = (int)(((float)bannerSize.getHeightInPixels(mActivityInstance)) / mScreenDensity);
            }
        });
        uiThread.exec();
    }

    public void setPos(final int posX, final int posY)
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                mBannerView.setX(posX * mScreenDensity);
                mBannerView.setY(posY * mScreenDensity);
            }
        });
        uiThread.exec();
    }

    public void setUnitId(final String unitId)
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                mBannerView.setAdUnitId(unitId);
            }
        });
        uiThread.exec();
    }

    public void show()
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                if(mBannerLoaded == false)
                {
                    AdRequest.Builder bannerRequest = new AdRequest.Builder();

                    if(mKeywordsList != null)
                    {
                        for(String keyword : mKeywordsList)
                        {
                            bannerRequest.addKeyword(keyword);
                        }
                    }
                    setExtraOptions(bannerRequest);
                    mBannerView.loadAd(bannerRequest.build());

                    bannerEvent(EVENT_LOADING);
                }
                mBannerView.setVisibility(View.VISIBLE);
            }
        });
        uiThread.exec();
    }

    public void hide()
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                mBannerView.setVisibility(View.GONE);
            }
        });
        uiThread.exec();
    }

    public void reload()
    {
        destroyBanner();
        createBanner();
    }

    public void appStateChanged(int newState)
    {
        switch(newState)
        {
            case APP_STATE_CREATE:
                createBanner();
                break;
            case APP_STATE_START:
                if(mBannerView != null)
                {
                    mActivityInstance.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            mBannerView.resume();
                        }
                    });
                }
                break;
            case APP_STATE_STOP:
                if(mBannerView != null)
                {
                    mActivityInstance.runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            mBannerView.pause();
                        }
                    });
                }
                break;
            case APP_STATE_DESTROY:
                destroyBanner();
                break;
        }
    }

    private void createBanner()
    {
        if(mBannerView != null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                final FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);

                mBannerView = new AdView(mActivityInstance);
                mBannerView.setLayoutParams(layoutParams);
                mBannerView.setBackgroundColor(Color.BLACK);
                mBannerView.setAdListener(mBannerListener);
                mBannerView.setVisibility(View.GONE);
                mViewGroup.addView(mBannerView);
            }
        });
        uiThread.exec();
    }

    private void destroyBanner()
    {
        if(mBannerView == null)
        {
            return;
        }

        SyncRunOnUiThread uiThread = new SyncRunOnUiThread(mActivityInstance, new SyncRunOnUiThread.SyncRunOnUiThreadListener()
        {
            public void runOnUIThread()
            {
                mViewGroup.removeView(mBannerView);
                mBannerView.destroy();
                mBannerView = null;
                mBannerLoaded = false;
            }
        });
        uiThread.exec();
    }

    private int getDisplayPixelWidth()
    {
        final DisplayMetrics displayMetrics = mActivityInstance.getResources().getDisplayMetrics();
        int adWidthPixels = displayMetrics.widthPixels;

        if(VERSION.SDK_INT >= VERSION_CODES.R)
        {
            final WindowMetrics windowMetrics = mActivityInstance.getWindowManager().getCurrentWindowMetrics();
            adWidthPixels = windowMetrics.getBounds().width();
        }

        return (int)(((float)adWidthPixels) / mScreenDensity);
    }

    private class BannerListener extends AdListener
    {
        @Override
        public void onAdLoaded()
        {
            final AdSize bannerSize = mBannerView.getAdSize();

            mBannerPixelsSize.width  = (int)(((float)bannerSize.getWidthInPixels(mActivityInstance)) / mScreenDensity);
            mBannerPixelsSize.height = (int)(((float)bannerSize.getHeightInPixels(mActivityInstance)) / mScreenDensity);
            bannerEvent(EVENT_LOADED);
            mBannerLoaded = true;
        }

        @Override
        public void onAdClosed()
        {
            bannerEvent(EVENT_CLOSED);
        }

        @Override
        public void onAdClicked()
        {
            bannerEvent(EVENT_CLICKED);
        }

        @Override
        public void onAdFailedToLoad(@NonNull LoadAdError adError)
        {
            int errorId = 0;

            switch(adError.getCode())
            {
                case AdRequest.ERROR_CODE_INTERNAL_ERROR:
                    errorId = ERROR_INTERNAL;
                    break;
                case AdRequest.ERROR_CODE_NETWORK_ERROR:
                    errorId = ERROR_NETWORK;
                    break;
                case AdRequest.ERROR_CODE_INVALID_REQUEST:
                    errorId = ERROR_INVALID_REQUEST;
                    break;
                case AdRequest.ERROR_CODE_NO_FILL:
                    errorId = ERROR_NO_FILL;
                    break;
            }

            bannerError(errorId);
        }
    }

    public static class BannerSize
    {
        public int width = 0;
        public int height = 0;
    }

    private static final int ERROR_INTERNAL = 0;
    private static final int ERROR_NETWORK = 1;
    private static final int ERROR_INVALID_REQUEST = 2;
    private static final int ERROR_NO_FILL = 3;

    private static final int EVENT_LOADING = 0;
    private static final int EVENT_LOADED = 1;
    private static final int EVENT_CLOSED = 2;
    private static final int EVENT_CLICKED = 3;

    private static final int TYPE_BANNER = 0;
    private static final int TYPE_FULL_BANNER = 1;
    private static final int TYPE_LARGE_BANNER = 2;
    private static final int TYPE_MEDIUM_RECTANGLE = 3;
    private static final int TYPE_WIDE_SKYSCRAPER = 4;
    private static final int TYPE_LEADERBOARD = 5;
    private static final int TYPE_INLINE_ADAPTIVE_BANNER = 6;
    private static final int TYPE_LANDSCAPE_INLINE_ADAPTIVE_BANNER = 7;
    private static final int TYPE_PORTRAIT_INLINE_ADAPTIVE_BANNER = 8;
    private static final int TYPE_CURRENT_ORIENTATION_INLINE_ADAPTIVE_BANNER = 9;
    private static final int TYPE_LARGE_ANCHORED_ADAPTIVE_BANNER = 10;
    private static final int TYPE_LARGE_LANDSCAPE_ANCHORED_ADAPTIVE_BANNER = 11;
    private static final int TYPE_LARGE_PORTRAIT_ANCHORED_ADAPTIVE_BANNER = 12;

    private static final int APP_STATE_CREATE = 0;
    private static final int APP_STATE_START = 1;
    private static final int APP_STATE_STOP = 2;
    private static final int APP_STATE_DESTROY = 3;

    private static native void bannerEvent(int eventId);
    private static native void bannerError(int errorId);
}
