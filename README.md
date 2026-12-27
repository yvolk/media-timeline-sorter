# Media Timeline Sorter

## Purpose
This is a command line tool to join several sequences (bunches, timelines)
of image and video files into one sequence of files with names, sorted chronologically.
These are usually files, created at different devices 
at the same time period, e.g. during two weeks...
 
I use it since 2006 to organize photos and videos that we and our friends
shot during our vacation trips. We ride and walk together, take similar pictures
of the same wonders and of each other. On our return home we have several bunches of files,
often thousands of files in each bunch.

It's very inconvenient to watch each bunch of files separately, especially when 
you are looking for the best shot of some place or an event.

This tool allows creating one bunch out of many, as if all shots were made by one person
using one device. In the end we can see all these files in one go chronologically. 

## Files preparation

Each bunch of files should be prepared separately.

1. Assign unique alphabetic *key* (usually two or three letters are enough) 
to each bunch of files. It should remind you of an origin of each file.  
Prepend each file name (of both image and video files) with "keyNNNN-", where "NNNN" is 
a chronological sequence number of a file in this bunch. I usually do this using 
[Total Commander](https://www.ghisler.com/) 's "Multi-Rename Tool" feature. 
This is easy, because files shot by one device
usually have names that are already sorted chronologically OR have consistent 
file modification dates.
   
So you will have bunches e.g. like this:

yv001-DSC-9031.jpg  
yv002-DSC-9035.jpg  
yv003-MOV-5588.mts  
yv004-DSC-9036.jpg  
...

2. Set file date of each image file to its EXIF's Date Taken. 
I usually use [GeoSetter](https://geosetter.de) tool for this. 
Quite often I have to use "Time shift" feature of GeoSetter when photos, 
created on some device, have incorrect Date/Time.

Actually, this is a case for all devices that are not connected to the Internet. 
This also often occurs when travelling to the other Time Zone.

3. Copy files from all bunches to the same folder. 

## Build

The project uses Kotlin 2.5.0 and Gradle Kotlin DSL. The executable JAR includes
the Kotlin runtime.

Install JDK 25 and set `JAVA_HOME` to its installation directory.
From the project root, run `./gradlew clean build` on macOS or Linux,
or `.\gradlew.bat clean build` on Windows. The Gradle wrapper downloads
Gradle on first use, runs the tests, and builds the executable JAR at
`build/libs/media-timeline-sorter-1.0.5.jar`.

## Usage

Open a terminal in the folder containing the prepared media files.
Run the following command with Java 25, replacing the path with the
absolute path to your JAR.

```sh
java -jar /path/to/media-timeline-sorter-1.0.5.jar
```

The tool renames files and can adjust modification times in the current
directory. Try it on copies first. Each filename gets a sequence number,
creating a joined sequence like this:

0001-es001-IMG_20200731_171525.jpg  
0002-yv001-DSC-9031.jpg  
0003-es002-IMG_20200731_171604.jpg  
0004-yv002-DSC-9035.jpg  
0005-yv003-MOV-5588.mts  
0006-yv004-DSC-9036.jpg  
...

In a case files weren't renamed, see its output with errors (these are usually 
inconsistencies between file times and file numbers in prefixes...)
 
On Windows, you can redirect output to a log outside the media folder
to inspect any errors.

```bat
java -jar "C:\java\app\MediaTimelineSorter\build\libs\media-timeline-sorter-1.0.5.jar" > "%TEMP%\media-timeline-sorter.log" 2>&1
```

Relaunch the tool after any correction, no manual renaming is needed.
