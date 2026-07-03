import 'package:flutter/material.dart';
import 'dart:io';

/// A modal bottom sheet for selecting attachments to send in a secure chat.
/// Integrates with the local storage encryption workflow.
class AttachmentBottomSheet extends StatelessWidget {
  final Function(File, String) onAttachmentSelected;

  const AttachmentBottomSheet({
    Key? key,
    required this.onAttachmentSelected,
  }) : super(key: key);

  static void show(BuildContext context, Function(File, String) onSelected) {
    showModalBottomSheet(
      context: context,
      backgroundColor: Colors.transparent,
      builder: (BuildContext context) {
        return AttachmentBottomSheet(onAttachmentSelected: onSelected);
      },
    );
  }

  Future<void> _handleFileSelection(BuildContext context, String type) async {
    // 1. Open file picker / image picker based on type (Photos, Videos, Documents)
    // final pickedFile = await FilePicker.platform.pickFiles(type: FileType.media);
    // File file = File(pickedFile.path);

    // 2. Encrypt file locally before sending/saving
    // final encryptedFile = await _encryptForStorage(file);

    // 3. Pass to chat workflow
    // onAttachmentSelected(encryptedFile, type);
    
    Navigator.pop(context);
  }

  /*
  Future<File> _encryptForStorage(File originalFile) async {
    // Implement AES-GCM or ChaCha20 encryption using the conversation's symmetric key
    // final key = await StorageKeyManager.getConversationKey(conversationId);
    // return await EncryptionService.encryptFile(originalFile, key);
  }
  */

  @override
  Widget build(BuildContext context) {
    return Container(
      margin: const EdgeInsets.all(8.0),
      decoration: BoxDecoration(
        color: Theme.of(context).cardColor,
        borderRadius: BorderRadius.circular(16.0),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(vertical: 24.0, horizontal: 16.0),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                _buildAttachmentOption(
                  context,
                  icon: Icons.insert_drive_file,
                  color: Colors.indigo,
                  label: 'Document',
                  onTap: () => _handleFileSelection(context, 'document'),
                ),
                _buildAttachmentOption(
                  context,
                  icon: Icons.camera_alt,
                  color: Colors.pink,
                  label: 'Camera',
                  onTap: () => _handleFileSelection(context, 'camera'),
                ),
                _buildAttachmentOption(
                  context,
                  icon: Icons.photo,
                  color: Colors.purple,
                  label: 'Gallery',
                  onTap: () => _handleFileSelection(context, 'gallery'),
                ),
              ],
            ),
            const SizedBox(height: 24),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                _buildAttachmentOption(
                  context,
                  icon: Icons.headset,
                  color: Colors.orange,
                  label: 'Audio',
                  onTap: () => _handleFileSelection(context, 'audio'),
                ),
                _buildAttachmentOption(
                  context,
                  icon: Icons.location_on,
                  color: Colors.green,
                  label: 'Location',
                  onTap: () => _handleFileSelection(context, 'location'),
                ),
                _buildAttachmentOption(
                  context,
                  icon: Icons.person,
                  color: Colors.blue,
                  label: 'Contact',
                  onTap: () => _handleFileSelection(context, 'contact'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildAttachmentOption(
    BuildContext context, {
    required IconData icon,
    required Color color,
    required String label,
    required VoidCallback onTap,
  }) {
    return GestureDetector(
      onTap: onTap,
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          CircleAvatar(
            radius: 30,
            backgroundColor: color,
            child: Icon(icon, color: Colors.white, size: 28),
          ),
          const SizedBox(height: 8),
          Text(
            label,
            style: Theme.of(context).textTheme.labelMedium,
          ),
        ],
      ),
    );
  }
}
