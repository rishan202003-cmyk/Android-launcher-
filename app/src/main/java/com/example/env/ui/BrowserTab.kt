package com.example.env.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.env.data.UrlSanitizer
import com.example.env.model.BrowserBookmark
import com.example.env.model.BrowserCommand
import com.example.env.model.DefaultBookmarks
import com.example.env.model.EnvUiState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserTab(
  uiState: EnvUiState,
  onNavigateUrl: (String) -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReload: () -> Unit,
  onHome: () -> Unit,
  onNavStateChanged: (url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onError: (String?) -> Unit,
  onBlockedScheme: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val blockedMessage = stringResource(R.string.browser_blocked_scheme)
  var addressInput by remember(uiState.browserUrlDisplay) {
    mutableStateOf(uiState.browserUrlDisplay)
  }

  val webView = remember {
    WebView(context).apply {
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        builtInZoomControls = true
        displayZoomControls = false
        loadWithOverviewMode = true
        useWideViewPort = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          safeBrowsingEnabled = true
        }
      }
      webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
          onProgressChanged(newProgress)
        }
      }
      webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
          view: WebView?,
          request: WebResourceRequest?,
        ): Boolean {
          val url = request?.url?.toString()
          return if (UrlSanitizer.isAllowedNavigationUrl(url)) {
            false
          } else {
            onBlockedScheme(blockedMessage)
            true
          }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
          onError(null)
          if (url != null && view != null) {
            onNavStateChanged(url, view.canGoBack(), view.canGoForward())
          }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
          if (url != null && view != null) {
            onNavStateChanged(url, view.canGoBack(), view.canGoForward())
          }
          onProgressChanged(100)
        }

        override fun onReceivedError(
          view: WebView?,
          request: WebResourceRequest?,
          error: WebResourceError?,
        ) {
          if (request?.isForMainFrame == true) {
            onError(error?.description?.toString()?.ifBlank { "Network error" } ?: "Network error")
          }
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webView.stopLoading()
      webView.destroy()
    }
  }

  LaunchedEffect(uiState.browserCommandId) {
    when (uiState.browserCommand) {
      BrowserCommand.LOAD_URL -> {
        val target = uiState.browserTargetUrl
        if (target != null && UrlSanitizer.isAllowedNavigationUrl(target)) {
          webView.loadUrl(target)
        }
      }
      BrowserCommand.GO_BACK -> if (webView.canGoBack()) webView.goBack()
      BrowserCommand.GO_FORWARD -> if (webView.canGoForward()) webView.goForward()
      BrowserCommand.RELOAD -> webView.reload()
      BrowserCommand.HOME -> {
        webView.stopLoading()
        webView.loadUrl("about:blank")
      }
      BrowserCommand.NONE -> Unit
    }
  }

  BackHandler(enabled = uiState.browserTargetUrl != null) {
    if (webView.canGoBack()) {
      webView.goBack()
    } else {
      onHome()
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onBack,
            enabled = uiState.browserCanGoBack,
            modifier = Modifier.testTag("browser_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_browser_back),
            )
          }

          OutlinedTextField(
            value = addressInput,
            onValueChange = { addressInput = it },
            placeholder = {
              Text(
                text = stringResource(R.string.browser_url_hint),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              val isHttps = addressInput.startsWith("https://", ignoreCase = true)
              Icon(
                imageVector = if (isHttps) Icons.Outlined.Lock else Icons.Rounded.Search,
                contentDescription = if (isHttps) stringResource(R.string.cd_secure_connection) else null,
                tint = if (isHttps) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(
              onGo = {
                focusManager.clearFocus()
                onNavigateUrl(addressInput)
              }
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("browser_url_input"),
          )

          IconButton(
            onClick = onForward,
            enabled = uiState.browserCanGoForward,
            modifier = Modifier.testTag("browser_forward_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = stringResource(R.string.cd_browser_forward),
            )
          }
          IconButton(
            onClick = if (uiState.browserTargetUrl != null) onReload else onHome,
            modifier = Modifier.testTag("browser_reload_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Refresh,
              contentDescription = stringResource(R.string.cd_browser_reload),
            )
          }
          IconButton(
            onClick = onHome,
            modifier = Modifier.testTag("browser_home_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Home,
              contentDescription = stringResource(R.string.cd_browser_home),
            )
          }
        }

        if (uiState.browserIsLoading) {
          LinearProgressIndicator(
            progress = { (uiState.browserProgress / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      if (uiState.browserTargetUrl == null) {
        BrowserStartPage(
          isOnline = uiState.diagnostics?.isOnline ?: true,
          onSelectBookmark = { onNavigateUrl(it.url) },
        )
      } else {
        AndroidView(
          factory = { webView },
          modifier = Modifier
            .fillMaxSize()
            .testTag("browser_webview"),
        )

        if (uiState.browserError != null) {
          Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
            modifier = Modifier.fillMaxSize(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
              )
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = stringResource(R.string.browser_error_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = uiState.browserError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = onReload,
                modifier = Modifier.testTag("browser_retry_button"),
              ) {
                Text(stringResource(R.string.browser_retry))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BrowserStartPage(
  isOnline: Boolean,
  onSelectBookmark: (BrowserBookmark) -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 620.dp)
        .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.Public,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(32.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.browser_start_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.browser_start_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      if (!isOnline) {
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.browser_offline_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(R.string.browser_bookmarks_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(12.dp))

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 140.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
      ) {
        items(DefaultBookmarks, key = { it.url }) { bookmark ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier
              .clip(RoundedCornerShape(18.dp))
              .clickable { onSelectBookmark(bookmark) }
              .testTag("bookmark_${bookmark.title.lowercase().replace(" ", "_")}"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(38.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = bookmark.title.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = bookmark.title,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = bookmark.domainLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}
