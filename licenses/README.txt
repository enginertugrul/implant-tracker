Licenses of the third-party software in Implant Takibi
======================================================

Implant Takibi itself is under the MIT License (see the file LICENSE).
The installers also contain the libraries and fonts below, which keep their
own licenses. THIRD-PARTY.txt lists every library with its exact version.
This folder contains the license texts and notices.

The library code is not changed. The build only merges the JAR files into one.


Libraries
---------

Apache License 2.0                                Apache-2.0.txt
  Byte Buddy                                      byte-buddy-NOTICE.txt
    contains ASM (BSD 3-Clause)                   byte-buddy-ASM.txt
  ClassMate                                       classmate-NOTICE.txt
  Flyway (flyway-core, flyway-mysql)
  Hibernate Commons Annotations
  HikariCP
  Jakarta Dependency Injection                    jakarta/inject-NOTICE.txt
  Jandex
  JBoss Logging

Eclipse Public License 2.0                        EPL-2.0-and-EDL-1.0.txt
  Jakarta Persistence                             jakarta/persistence-NOTICE.txt
  Jakarta Transactions                            jakarta/transaction-NOTICE.txt
  Logback (logback-classic, logback-core)
    Copyright (C) 1999-2026, QOS.ch. All rights reserved.

Eclipse Distribution License 1.0                  EPL-2.0-and-EDL-1.0.txt
  Angus Activation                                jakarta/activation-LICENSE.txt
                                                  jakarta/angus-NOTICE.txt
  istack commons
    Copyright (c) 1997, 2022 Oracle and/or its affiliates. All rights reserved.
  Jakarta Activation                              jakarta/activation-LICENSE.txt
                                                  jakarta/activation-NOTICE.txt
  Jakarta XML Binding                             jakarta/xml-bind-LICENSE.txt
                                                  jakarta/xml-bind-NOTICE.txt
  JAXB (jaxb-core, jaxb-runtime, txw2)            jakarta/jaxb-LICENSE.txt
                                                  jakarta/jaxb-NOTICE.txt

GNU LGPL 2.1 or later                             LGPL-2.1.txt
  Hibernate ORM (hibernate-core)

GNU LGPL 3                                        LGPL-3.0.txt, GPL-3.0.txt
  MaterialFX (materialfx, mfxcore, mfxeffects, mfxlocalization, mfxresources)
  VirtualizedFX
    Copyright (C) 2021-2023 Parisi Alessandro

GNU GPL 2 with the Classpath Exception            GPL-2.0-with-classpath-exception.txt
  JavaFX (base, controls, fxml, graphics, media)  javafx/
    contains GStreamer, GLib, libffi, the DirectShow samples, the IJG JPEG
    library and Mesa; their licenses are in the same folder

GNU GPL 2 with the Universal FOSS Exception       mysql-connector-j.txt
  MySQL Connector/J

BSD 3-Clause
  ANTLR 4 Runtime                                 antlr4.txt
  Protocol Buffers                                protobuf.txt

ISC
  jBCrypt                                         jbcrypt.txt

MIT
  SLF4J                                           slf4j.txt


Fonts
-----

  Comfortaa (inside MaterialFX)                   SIL OFL 1.1, comfortaa.txt
  Font Awesome Free (inside MaterialFX)           font-awesome.txt
  Open Sans (inside MaterialFX)                   Apache-2.0.txt
    Digitized data copyright (c) 2010-2011, Google Corporation.
  Roboto (inside MaterialFX)                      Apache-2.0.txt
    Copyright 2011 Google Inc. All Rights Reserved.
  Ubuntu                                          UFL.txt, next to the font files
                                                  inside the application JAR


Java runtime
------------

The installers contain a Java runtime. Its license files are in the folder
"legal" inside the folder "runtime".


Source code
-----------

The source code of every library is available on Maven Central:
https://repo1.maven.org/maven2/
Each version there has a file that ends with "-sources.jar".

The native code of JavaFX, including GStreamer and GLib, is at:
https://github.com/openjdk/jfx21u
Use the tag that starts with the JavaFX version in THIRD-PARTY.txt.

The source code of Implant Takibi is at:
https://github.com/enginertugrul/implant-tracker
You can use it to build the app with a changed version of a library.
