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
#pragma once

#include <QJniObject>
#include <QQmlEngine>
#include <QQuickItem>
#include <QQuickWindow>

class QAndroidAdMobBanner : public QQuickItem
{
    Q_PROPERTY(QString unitId READ getUnitId WRITE setUnitId)
    Q_PROPERTY(BANNER_TYPE type READ getType WRITE setType)
    Q_PROPERTY(QStringList keywords READ getKeywords WRITE setKeywords)
    Q_PROPERTY(bool nonPersonalizedAds READ getNonPersonalizedAds WRITE setNonPersonalizedAds)
    Q_PROPERTY(bool trackMovement READ getTrackMovement WRITE setTrackMovement)
    Q_PROPERTY(int inlineAdaptiveBannerMaxHeight READ getInlineAdaptiveBannerMaxHeight WRITE setInlineAdaptiveBannerMaxHeight)
    Q_PROPERTY(bool isBannerLoaded READ isBannerLoaded)
    QML_NAMED_ELEMENT(QtAndroidAdMobBanner)
    Q_OBJECT

public:
    QAndroidAdMobBanner(QQuickItem *parent = nullptr);
    ~QAndroidAdMobBanner();

    enum BANNER_TYPE
    {
        TYPE_NO_BANNER = -1,
        TYPE_BANNER = 0,
        TYPE_FULL_BANNER,
        TYPE_LARGE_BANNER,
        TYPE_MEDIUM_RECTANGLE,
        TYPE_WIDE_SKYSCRAPER,
        TYPE_LEADERBOARD,
        TYPE_INLINE_ADAPTIVE_BANNER,
        TYPE_LANDSCAPE_INLINE_ADAPTIVE_BANNER,
        TYPE_PORTRAIT_INLINE_ADAPTIVE_BANNER,
        TYPE_CURRENT_ORIENTATION_INLINE_ADAPTIVE_BANNER,
        TYPE_LARGE_ANCHORED_ADAPTIVE_BANNER,
        TYPE_LARGE_LANDSCAPE_ANCHORED_ADAPTIVE_BANNER,
        TYPE_LARGE_PORTRAIT_ANCHORED_ADAPTIVE_BANNER
    };
    Q_ENUM(BANNER_TYPE)
    enum ERROR_TYPE
    {
        ERROR_INTERNAL = 0,
        ERROR_NETWORK,
        ERROR_INVALID_REQUEST,
        ERROR_NO_FILL
    };
    Q_ENUM(ERROR_TYPE)

    Q_INVOKABLE bool show();
    Q_INVOKABLE bool hide();
    Q_INVOKABLE bool reload();

    const QString& getUnitId() const;
    void setUnitId(const QString &unitId);
    BANNER_TYPE getType() const;
    void setType(BANNER_TYPE type);
    int getInlineAdaptiveBannerMaxHeight() const;
    void setInlineAdaptiveBannerMaxHeight(int maxHeight);
    const QStringList& getKeywords() const;
    void setKeywords(const QStringList &keywordsList);
    bool getNonPersonalizedAds() const;
    void setNonPersonalizedAds(bool npa);
    bool getTrackMovement() const;
    void setTrackMovement(bool trackEnabled);
    bool isBannerLoaded() const;

    static const QMap<int, QAndroidAdMobBanner*>& instances();

Q_SIGNALS:
    void loadError(int errorId);
    void loading();
    void loaded();
    void closed();
    void clicked();

private Q_SLOTS:
    void applicationStateChanged(Qt::ApplicationState state);
    void screenGeometryChanged(const QRect &geometry);
    void windowChanged(QQuickWindow *win);
    void updatePosition();
    void updateSize();

private:
    const QJniObject m_javaAdMobBanner;
    static QMap<int, QAndroidAdMobBanner*> m_pInstancesMap;
    static int m_instancesCounter;
    const int m_instanceIndex;
    BANNER_TYPE m_bannerType;
    int m_inlineAdaptiveBannerMaxHeight;
    bool m_nonPersonalizedAds;
    bool m_trackMovement;
    bool m_bannerShowed;
    QString m_unitId;
    QStringList m_keywordsList;
    QPointF m_lastScreenPos;

    enum EVENT_TYPE
    {
        EVENT_LOADING = 0,
        EVENT_LOADED,
        EVENT_CLOSED,
        EVENT_CLICKED
    };

    static void bannerEvent(JNIEnv *env, jobject thiz, jint eventId);
    static void bannerError(JNIEnv *env, jobject thiz, jint errorId);

    enum APP_STATE
    {
        APP_STATE_CREATE = 0,
        APP_STATE_START,
        APP_STATE_STOP,
        APP_STATE_DESTROY
    };
    void setNewAppState(APP_STATE newState);
    void bannerLoaded();

    inline bool isInlineAdaptiveBanner() const;
};
